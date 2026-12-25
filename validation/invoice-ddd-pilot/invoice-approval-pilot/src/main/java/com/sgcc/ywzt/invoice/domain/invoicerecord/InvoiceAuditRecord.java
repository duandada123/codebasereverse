package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sgcc.ywzt.invoice.domain.invoicerecord.event.InvoiceApprovedEvent;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_audit_record", uniqueConstraints = {
    @UniqueConstraint(name = "uk_audit_scope", columnNames = "scope_hash"),
    @UniqueConstraint(name = "uk_audit_round_decision", columnNames = {"invoice_record_id", "review_round", "decision"}),
    @UniqueConstraint(name = "uk_audit_operation", columnNames = "operation_id")
})
public class InvoiceAuditRecord extends BaseJpaAggregate {
    @Column(name = "invoice_record_id", nullable = false)
    private long invoiceRecordId;
    @Column(name = "apply_flow_no", nullable = false, length = 128)
    private String applyFlowNo;
    @Column(name = "operate_user", nullable = false, length = 128)
    private String operateUser;
    @Column(name = "decision", nullable = false, length = 16)
    private String decision;
    @Column(name = "review_round", nullable = false)
    private long reviewRound;
    @Column(name = "operation_id", nullable = false, length = 36)
    private String operationId;
    @Column(name = "scope_hash", nullable = false, length = 64)
    private String scopeHash;
    @Column(name = "request_key", nullable = false, length = 128)
    private String requestKey;
    @Column(name = "payload_digest", nullable = false, length = 64)
    private String payloadDigest;

    protected InvoiceAuditRecord() {
    }

    public InvoiceAuditRecord(InvoiceApprovedEvent event) {
        ApprovalRequest request = event.getRequest();
        invoiceRecordId = request.getInvoiceId();
        applyFlowNo = event.getApplyFlowNo();
        operateUser = request.getActorId();
        decision = "PASS";
        reviewRound = request.getReviewRound();
        operationId = event.getOperationId();
        scopeHash = request.getScopeHash();
        requestKey = request.getRequestKey();
        payloadDigest = request.getPayloadDigest();
    }

    public void requireSameRequest(ApprovalRequest request) {
        if (!operateUser.equals(request.getActorId()) || !requestKey.equals(request.getRequestKey())
                || invoiceRecordId != request.getInvoiceId() || reviewRound != request.getReviewRound()
                || !payloadDigest.equals(request.getPayloadDigest())) {
            throw InvoiceAuditErrorCode.IDEMPOTENCY_CONFLICT.failure();
        }
    }
}
