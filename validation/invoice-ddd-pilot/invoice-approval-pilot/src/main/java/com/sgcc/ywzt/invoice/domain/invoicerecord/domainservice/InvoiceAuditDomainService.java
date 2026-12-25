package com.sgcc.ywzt.invoice.domain.invoicerecord.domainservice;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceAuditRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sgcc.ywzt.invoice.domain.invoicerecord.application.IInvoiceRecordService;
import com.sgcc.ywzt.invoice.domain.invoicerecord.dto.InvoiceAuditPassDto;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceAuditRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.repository.InvoiceRecordRepository;
import com.sgcc.ywzt.invoice.domain.invoicerecord.vo.InvoiceAuditVo;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.ApprovalAccessPolicy;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Locale;
import java.util.Optional;

@Service
public class InvoiceAuditDomainService {
    private final InvoiceRecordRepository invoices;
    private final InvoiceAuditRecordRepository decisions;
    private final IInvoiceRecordService invoiceRecordService;
    private final ApprovalAccessPolicy access;
    private final TransactionTemplate transaction;

    public InvoiceAuditDomainService(InvoiceRecordRepository invoices, InvoiceAuditRecordRepository decisions,
                                     IInvoiceRecordService invoiceRecordService,
                                     ApprovalAccessPolicy access, PlatformTransactionManager manager) {
        this.invoices = invoices;
        this.decisions = decisions;
        this.invoiceRecordService = invoiceRecordService;
        this.access = access;
        this.transaction = new TransactionTemplate(manager);
    }

    @Transactional(propagation = Propagation.NEVER)
    public InvoiceAuditVo auditPass(InvoiceAuditPassDto command) {
        if (command == null) {
            throw InvoiceAuditErrorCode.INVALID_INPUT.failure();
        }
        ApprovalRequest request = new ApprovalRequest(command.getInvoiceId(), command.getReviewRound(),
                command.getRequestKey(), access.currentActorId());
        try {
            return transaction.execute(status -> {
                InvoiceRecord invoice = authorizedTarget(request);
                Optional<InvoiceAuditRecord> existing = decisions.findByScopeHash(request.getScopeHash());
                if (existing.isPresent()) {
                    return replay(existing.get(), request);
                }

                this.invoiceRecordService.auditPass(invoice, request);
                InvoiceAuditRecord saved = decisions.findByScopeHash(request.getScopeHash())
                        .orElseThrow(InvoiceAuditErrorCode.PERSISTENCE_FAILED::failure);
                return replay(saved, request);
            });
        } catch (DataAccessException | TransactionException failure) {
            if (!isApprovalRace(failure)) {
                throw InvoiceAuditErrorCode.PERSISTENCE_FAILED.failure(failure);
            }
            // Read the winner only after the failed write transaction has rolled back.
            return transaction.execute(status -> {
                authorizedTarget(request);
                return decisions.findByScopeHash(request.getScopeHash())
                        .map(decision -> replay(decision, request))
                        .orElseThrow(() -> InvoiceAuditErrorCode.CONCURRENT_APPROVAL.failure(failure));
            });
        }
    }

    private InvoiceRecord authorizedTarget(ApprovalRequest request) {
        InvoiceRecord invoice = invoices.findById(request.getInvoiceId())
                .orElseThrow(InvoiceAuditErrorCode.NOT_FOUND::failure);
        access.requireAccess(request.getActorId(), invoice);
        return invoice;
    }

    private static InvoiceAuditVo replay(InvoiceAuditRecord decision, ApprovalRequest request) {
        decision.requireSameRequest(request);
        return new InvoiceAuditVo(decision.getInvoiceRecordId(), decision.getId(), decision.getOperationId());
    }

    private static boolean isApprovalRace(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof OptimisticLockingFailureException
                    || cause instanceof javax.persistence.OptimisticLockException) {
                return true;
            }
            if (cause instanceof ConstraintViolationException) {
                String constraint = ((ConstraintViolationException) cause).getConstraintName();
                if (constraint != null) {
                    String name = constraint.toLowerCase(Locale.ROOT);
                    if (name.contains("uk_audit_scope") || name.contains("uk_audit_round_decision")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
