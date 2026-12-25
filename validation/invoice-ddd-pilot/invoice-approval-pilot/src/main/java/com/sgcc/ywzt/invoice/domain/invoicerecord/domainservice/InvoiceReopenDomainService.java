package com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceChangeRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.application.IInvoiceRecordService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceReopenRecord.Stage;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceReopenRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceStatus;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.RedInvoiceResultDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceChangeRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceReopenRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo.Reason;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo.Status;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceReopenVo;
import com.sgcc.ywzt.invoice.domain.request.repository.InvoiceResultBindingRepository;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.InvoiceResultSourcePolicy;
import com.sgcc.ywzt.invoice.infrastructure.facade.ReopenContinuationAccessPolicy;
import com.sgcc.ywzt.invoice.infrastructure.utils.JpaWriteConflictUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Service
public class InvoiceReopenDomainService {
    private final InvoiceResultSourcePolicy sourcePolicy;
    private final ReopenContinuationAccessPolicy continuationAccess;
    private final InvoiceReopenRecordRepository requests;
    private final InvoiceResultBindingRepository blueBindings;
    private final InvoiceChangeRecordRepository facts;
    private final InvoiceRecordRepository invoices;
    private final IInvoiceRecordService invoiceRecordService;
    private final OrderApplyRecordRepository orders;
    private final TransactionTemplate transaction;

    @PersistenceContext
    private EntityManager entityManager;

    public InvoiceReopenDomainService(InvoiceResultSourcePolicy sourcePolicy, ReopenContinuationAccessPolicy continuationAccess,
                            InvoiceReopenRecordRepository requests, InvoiceResultBindingRepository blueBindings,
                            InvoiceChangeRecordRepository facts, InvoiceRecordRepository invoices,
                            OrderApplyRecordRepository orders, IInvoiceRecordService invoiceRecordService,
                            PlatformTransactionManager manager) {
        this.sourcePolicy = sourcePolicy;
        this.continuationAccess = continuationAccess;
        this.requests = requests;
        this.blueBindings = blueBindings;
        this.facts = facts;
        this.invoices = invoices;
        this.invoiceRecordService = invoiceRecordService;
        this.orders = orders;
        this.transaction = new TransactionTemplate(manager);
        this.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
    }

    @Transactional(propagation = Propagation.NEVER)
    public InvoiceReopenVo confirmRed(RedInvoiceResultDto command) {
        if (command == null) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        String scope = InvoiceFaceDetails.requireIdentifier(sourcePolicy.requireSourceScope(command.getChannelRequestRef()));
        return execute(() -> confirmInTransaction(scope, command), () -> {
            InvoiceReopenRecord request = findChannelRequest(scope, command);
            return request == null ? null : confirmedOutcome(request, command);
        }, "uk_invoice_ticket", "uk_red_reopen", "uk_red_original");
    }

    @Transactional(propagation = Propagation.NEVER)
    public InvoiceReopenVo resumeFollowUp(String reopenRequestId) {
        String requestId = InvoiceFaceDetails.requireIdentifier(reopenRequestId);
        continuationAccess.requireAccess(requestId);
        return execute(() -> resumeInTransaction(requestId), () -> {
            InvoiceReopenRecord request = findRequest(requestId);
            return request == null ? null : followUpWinner(request);
        }, "uk_invoice_flow", "uk_invoice_reopen");
    }

    private InvoiceReopenVo confirmInTransaction(String scope, RedInvoiceResultDto command) {
        InvoiceReopenRecord request = findChannelRequest(scope, command);
        if (request == null) {
            return InvoiceReopenVo.review(Reason.UNKNOWN_REQUEST);
        }
        InvoiceReopenVo existing = confirmedOutcome(request, command);
        if (existing != null) {
            return existing;
        }
        InvoiceRecord original = invoices.findById(request.getOriginalInvoiceId()).orElse(null);
        if (request.getProcessState() != Stage.WAITING_RED || original == null || !original.canConfirmRed()) {
            existing = confirmedOutcome(request, command);
            return existing == null ? InvoiceReopenVo.review(Reason.INVALID_ORIGINAL_STATE) : existing;
        }

        this.invoiceRecordService.confirmRedInvoice(original);
        InvoiceChangeRecord red = facts.saveAndFlush(InvoiceChangeRecord.red(request, command.getChannelInvoiceId(),
                command.getDetails()));
        request.confirmRed(red.getId());
        requests.saveAndFlush(request);
        return InvoiceReopenVo.progress(Status.RED_CONFIRMED, request);
    }

    private InvoiceReopenVo confirmedOutcome(InvoiceReopenRecord request, RedInvoiceResultDto command) {
        if (!matchesOriginalBlue(request, command.getOriginalChannelInvoiceId())) {
            return InvoiceReopenVo.review(Reason.ORIGINAL_MISMATCH);
        }
        List<InvoiceChangeRecord> matches = facts.findRedMatches(request.getSourceScope(),
                command.getChannelInvoiceId(), request.getId(), request.getOriginalBlueFactId());
        if (matches.isEmpty()) {
            return null;
        }
        for (InvoiceChangeRecord fact : matches) {
            if (!request.getId().equals(fact.getReopenRecordId())
                    || !command.getChannelInvoiceId().equals(fact.getChannelInvoiceId())
                    || !command.getDetails().equals(fact.getDetails())
                    || !belongsToRequest(fact, request)) {
                return InvoiceReopenVo.review(Reason.FACT_CONFLICT);
            }
        }
        // The matching fact and request phase commit together. Refresh any earlier snapshot of the request.
        entityManager.refresh(request);
        if (!Objects.equals(request.getRedFactId(), matches.get(0).getId())) {
            return InvoiceReopenVo.review(Reason.FACT_CONFLICT);
        }
        return InvoiceReopenVo.progress(Status.ALREADY_CONFIRMED, request);
    }

    private boolean matchesOriginalBlue(InvoiceReopenRecord request, String originalTicket) {
        InvoiceChangeRecord blue = facts.findById(request.getOriginalBlueFactId()).orElse(null);
        if (blue == null || blue.getInvoiceKind() != InvoiceChangeRecord.BLUE_TICKET || blue.getBindingId() == null
                || !request.getSourceScope().equals(blue.getSourceScope())
                || !originalTicket.equals(blue.getChannelInvoiceId())
                || request.getOriginalInvoiceId() != blue.getInvoiceRecordId()
                || request.getProcessingGeneration() != blue.getProcessingGeneration()) {
            return false;
        }
        return blueBindings.findById(blue.getBindingId())
                .filter(binding -> binding.isFullCoverage()
                        && binding.getOrderApplyId() == request.getOrderApplyId()
                        && binding.getInvoiceRecordId() == request.getOriginalInvoiceId()
                        && binding.getProcessingGeneration() == request.getProcessingGeneration()
                        && request.getSourceScope().equals(binding.getSourceScope()))
                .isPresent();
    }

    private InvoiceReopenVo resumeInTransaction(String requestId) {
        InvoiceReopenRecord request = findRequest(requestId);
        if (request == null) {
            return InvoiceReopenVo.review(Reason.UNKNOWN_REQUEST);
        }
        if (request.getProcessState() == Stage.FOLLOW_UP_CREATED) {
            return InvoiceReopenVo.progress(Status.ALREADY_CREATED, request);
        }
        if (request.getProcessState() != Stage.RED_CONFIRMED_PENDING || request.getRedFactId() == null
                || !facts.findById(request.getRedFactId()).filter(red -> belongsToRequest(red, request)).isPresent()) {
            return InvoiceReopenVo.review(Reason.RED_NOT_CONFIRMED);
        }

        InvoiceRecord original = invoices.findById(request.getOriginalInvoiceId()).orElse(null);
        if (original == null || original.getInvoiceStatus() != InvoiceStatus.DISCARD) {
            return InvoiceReopenVo.review(Reason.INVALID_ORIGINAL_STATE);
        }
        OrderApplyRecord order = orders.findById(request.getOrderApplyId()).orElse(null);
        if (order == null || !order.canTransferToFollowUp(request.getOriginalInvoiceId(),
                request.getProcessingGeneration())) {
            return existingFollowUpOrReview(request, Reason.STALE_OWNERSHIP);
        }
        if (invoices.findByApplyFlowNo(request.getFollowUpApplyFlowNo()).isPresent()) {
            return existingFollowUpOrReview(request, Reason.FOLLOW_UP_FLOW_CONFLICT);
        }

        InvoiceRecord followUp = this.invoiceRecordService.createFollowUpInvoice(
                original, request.getFollowUpApplyFlowNo(), request.getId());
        order.transferToFollowUp(original.getId(), request.getProcessingGeneration(), followUp.getId());
        orders.saveAndFlush(order);
        request.recordFollowUp(followUp.getId());
        requests.saveAndFlush(request);
        return InvoiceReopenVo.progress(Status.FOLLOW_UP_CREATED, request);
    }

    private InvoiceReopenVo existingFollowUpOrReview(InvoiceReopenRecord request, Reason reason) {
        entityManager.refresh(request);
        return request.getProcessState() == Stage.FOLLOW_UP_CREATED
                ? InvoiceReopenVo.progress(Status.ALREADY_CREATED, request)
                : InvoiceReopenVo.review(reason);
    }

    private InvoiceReopenVo followUpWinner(InvoiceReopenRecord request) {
        if (request.getProcessState() == Stage.FOLLOW_UP_CREATED) {
            return InvoiceReopenVo.progress(Status.ALREADY_CREATED, request);
        }
        if (invoices.findByApplyFlowNo(request.getFollowUpApplyFlowNo()).isPresent()) {
            return InvoiceReopenVo.review(Reason.FOLLOW_UP_FLOW_CONFLICT);
        }
        return null;
    }

    private static boolean belongsToRequest(InvoiceChangeRecord red, InvoiceReopenRecord request) {
        return red.getInvoiceKind() == InvoiceChangeRecord.RED_TICKET
                && request.getId().equals(red.getReopenRecordId())
                && Objects.equals(request.getOriginalBlueFactId(), red.getOriginalBlueFactId())
                && red.getInvoiceRecordId() == request.getOriginalInvoiceId()
                && red.getProcessingGeneration() == request.getProcessingGeneration()
                && request.getSourceScope().equals(red.getSourceScope());
    }

    private InvoiceReopenRecord findChannelRequest(String scope, RedInvoiceResultDto command) {
        return requests.findBySourceScopeAndChannelRequestRef(scope, command.getChannelRequestRef())
                .filter(request -> scope.equals(request.getSourceScope())
                        && command.getChannelRequestRef().equals(request.getChannelRequestRef()))
                .orElse(null);
    }

    private InvoiceReopenRecord findRequest(String requestId) {
        return requests.findByReopenRequestId(requestId)
                .filter(request -> requestId.equals(request.getReopenRequestId())).orElse(null);
    }

    private InvoiceReopenVo execute(Supplier<InvoiceReopenVo> write, Supplier<InvoiceReopenVo> recover,
                                     String... knownConstraints) {
        try {
            return transaction.execute(status -> write.get());
        } catch (DataAccessException | TransactionException failure) {
            if (!JpaWriteConflictUtils.matches(failure, knownConstraints)) {
                throw InvoiceResultErrorCode.PERSISTENCE_FAILED.failure(failure);
            }
            InvoiceReopenVo outcome = transaction.execute(status -> recover.get());
            if (outcome == null) {
                throw InvoiceResultErrorCode.RETRY_REQUIRED.failure(failure);
            }
            return outcome;
        }
    }
}
