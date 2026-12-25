package com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceChangeRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.application.IInvoiceRecordService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.BlueInvoiceResultDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceChangeRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo.Reason;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.BlueInvoiceResultVo;
import com.sgcc.ywzt.invoice.domain.request.InvoiceResultBinding;
import com.sgcc.ywzt.invoice.domain.request.repository.InvoiceResultBindingRepository;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.InvoiceResultSourcePolicy;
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

@Service
public class InvoiceResultDomainService {
    private final InvoiceResultSourcePolicy sourcePolicy;
    private final InvoiceResultBindingRepository bindings;
    private final InvoiceRecordRepository invoices;
    private final IInvoiceRecordService invoiceRecordService;
    private final OrderApplyRecordRepository orders;
    private final InvoiceChangeRecordRepository facts;
    private final TransactionTemplate transaction;

    public InvoiceResultDomainService(InvoiceResultSourcePolicy sourcePolicy, InvoiceResultBindingRepository bindings,
                                    InvoiceRecordRepository invoices, OrderApplyRecordRepository orders,
                                    InvoiceChangeRecordRepository facts, IInvoiceRecordService invoiceRecordService,
                                    PlatformTransactionManager manager) {
        this.sourcePolicy = sourcePolicy;
        this.bindings = bindings;
        this.invoices = invoices;
        this.invoiceRecordService = invoiceRecordService;
        this.orders = orders;
        this.facts = facts;
        this.transaction = new TransactionTemplate(manager);
        this.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
    }

    @Transactional(propagation = Propagation.NEVER)
    public BlueInvoiceResultVo handleInvoiceResult(BlueInvoiceResultDto command) {
        if (command == null) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        String scope = InvoiceFaceDetails.requireIdentifier(sourcePolicy.requireSourceScope(command.getChannelRequestRef()));
        try {
            return transaction.execute(status -> acceptInTransaction(scope, command));
        } catch (DataAccessException | TransactionException failure) {
            if (!JpaWriteConflictUtils.matches(failure, "uk_invoice_ticket", "uk_blue_binding")) {
                throw InvoiceResultErrorCode.PERSISTENCE_FAILED.failure(failure);
            }
            // A competing insert or version update can be classified after the failed transaction rolls back.
            return transaction.execute(status -> {
                InvoiceResultBinding binding = findBinding(scope, command);
                BlueInvoiceResultVo existing = binding == null ? null : existingOutcome(binding, command);
                if (existing == null) {
                    throw InvoiceResultErrorCode.RETRY_REQUIRED.failure(failure);
                }
                return existing;
            });
        }
    }

    private BlueInvoiceResultVo acceptInTransaction(String scope, BlueInvoiceResultDto command) {
        InvoiceResultBinding binding = findBinding(scope, command);
        if (binding == null) {
            return BlueInvoiceResultVo.review(Reason.UNKNOWN_REQUEST);
        }

        BlueInvoiceResultVo existing = existingOutcome(binding, command);
        if (existing != null) {
            return existing;
        }
        if (!binding.isFullCoverage()) {
            return BlueInvoiceResultVo.review(Reason.INCOMPLETE_COVERAGE);
        }

        InvoiceRecord invoice = invoices.findById(binding.getInvoiceRecordId()).orElse(null);
        OrderApplyRecord order = orders.findById(binding.getOrderApplyId()).orElse(null);
        if (invoice == null || order == null) {
            return BlueInvoiceResultVo.review(Reason.MISSING_TARGET);
        }
        long generation = binding.getProcessingGeneration();
        if (!order.canComplete(binding.getInvoiceRecordId(), generation, invoice.isFollowUp())) {
            return existingOrReview(binding, command, Reason.STALE_OWNERSHIP);
        }
        if (!invoice.canCompleteBlue()) {
            return existingOrReview(binding, command, Reason.INVALID_INVOICE_STATE);
        }

        order.complete(binding.getInvoiceRecordId(), generation, invoice.isFollowUp());
        this.invoiceRecordService.completeInvoice(invoice);
        orders.saveAndFlush(order);
        InvoiceChangeRecord fact = facts.saveAndFlush(new InvoiceChangeRecord(binding,
                command.getChannelInvoiceId(), command.getDetails()));
        return BlueInvoiceResultVo.accepted(fact, false);
    }

    private InvoiceResultBinding findBinding(String scope, BlueInvoiceResultDto command) {
        return bindings.findBySourceScopeAndChannelRequestRef(scope, command.getChannelRequestRef())
                .filter(binding -> scope.equals(binding.getSourceScope())
                        && command.getChannelRequestRef().equals(binding.getChannelRequestRef()))
                .orElse(null);
    }

    private BlueInvoiceResultVo existingOrReview(InvoiceResultBinding binding, BlueInvoiceResultDto command,
                                                       Reason reason) {
        // Another transaction may have committed after the first lookup and before the state was read.
        BlueInvoiceResultVo existing = existingOutcome(binding, command);
        return existing == null ? BlueInvoiceResultVo.review(reason) : existing;
    }

    private BlueInvoiceResultVo existingOutcome(InvoiceResultBinding binding, BlueInvoiceResultDto command) {
        List<InvoiceChangeRecord> matches = facts.findBlueMatches(
                binding.getSourceScope(), command.getChannelInvoiceId(), binding.getId());
        if (matches.isEmpty()) {
            return null;
        }
        for (InvoiceChangeRecord fact : matches) {
            if (!binding.getId().equals(fact.getBindingId())) {
                return BlueInvoiceResultVo.review(Reason.TICKET_BOUND_ELSEWHERE);
            }
        }
        InvoiceChangeRecord fact = matches.get(0);
        if (!fact.getChannelInvoiceId().equals(command.getChannelInvoiceId())) {
            return BlueInvoiceResultVo.review(Reason.REQUEST_HAS_ANOTHER_TICKET);
        }
        if (!fact.getDetails().equals(command.getDetails())) {
            return BlueInvoiceResultVo.review(Reason.FACT_CONTENT_CONFLICT);
        }
        return BlueInvoiceResultVo.accepted(fact, true);
    }

}
