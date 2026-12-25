package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sgcc.ywzt.invoice.domain.invoicerecord.event.InvoiceApprovedEvent;
import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceAuditErrorCode;
import com.sinogale.common.constants.ValidStatus;
import com.sinogale.jpa.converter.ValidStatusConverter;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import java.util.UUID;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_record", uniqueConstraints = {
    @UniqueConstraint(name = "uk_invoice_flow", columnNames = "apply_flow_no"),
    @UniqueConstraint(name = "uk_invoice_reopen", columnNames = "reopen_record_id")
})
public class InvoiceRecord extends BaseJpaAggregate {
    @Column(name = "apply_flow_no", nullable = false, length = 128)
    private String applyFlowNo;
    @Column(name = "apply_batch_no")
    private Long applyBatchNo;
    @Column(name = "invoice_type", nullable = false)
    @Convert(converter = InvoiceTypeConverter.class)
    private InvoiceType invoiceType;
    @Column(name = "invoice_status", nullable = false)
    @Convert(converter = InvoiceStatusConverter.class)
    private InvoiceStatus invoiceStatus;
    @Column(name = "audit_status", nullable = false)
    @Convert(converter = AuditStatusConverter.class)
    private AuditStatus auditStatus;
    @Column(name = "valid_status", nullable = false)
    @Convert(converter = ValidStatusConverter.class)
    private ValidStatus validStatus;
    @Column(name = "review_round", nullable = false)
    private long reviewRound;
    @Column(name = "origin_invoice_record_id", updatable = false)
    private Long originInvoiceRecordId;
    @Column(name = "reopen_record_id", updatable = false)
    private Long reopenRecordId;

    protected InvoiceRecord() {
    }

    public InvoiceRecord(String applyFlowNo, Long applyBatchNo, InvoiceType invoiceType,
                         InvoiceStatus invoiceStatus, AuditStatus auditStatus,
                         ValidStatus validStatus, long reviewRound) {
        this.applyFlowNo = applyFlowNo;
        this.applyBatchNo = applyBatchNo;
        this.invoiceType = invoiceType;
        this.invoiceStatus = invoiceStatus;
        this.auditStatus = auditStatus;
        this.validStatus = validStatus;
        this.reviewRound = reviewRound;
    }

    public boolean canCompleteBlue() {
        return invoiceType == InvoiceType.SPECIAL_INVOICE
                && auditStatus == AuditStatus.REVIEW_PASS && invoiceStatus == InvoiceStatus.WAITING;
    }

    public boolean isFollowUp() {
        return originInvoiceRecordId != null && reopenRecordId != null;
    }

    public boolean canConfirmRed() {
        return invoiceType == InvoiceType.SPECIAL_INVOICE
                && auditStatus == AuditStatus.REVIEW_PASS && invoiceStatus == InvoiceStatus.MAKING_RED;
    }

    public void confirmRed() {
        if (!canConfirmRed()) {
            throw new IllegalStateException("The original invoice is outside the red confirmation step");
        }
        invoiceStatus = InvoiceStatus.DISCARD;
    }

    public InvoiceRecord createFollowUp(String applyFlowNo, long reopenId) {
        if (invoiceStatus != InvoiceStatus.DISCARD || getId() == null || reopenId <= 0) {
            throw new IllegalStateException("A confirmed original invoice is required");
        }
        InvoiceRecord followUp = new InvoiceRecord(applyFlowNo, null, InvoiceType.SPECIAL_INVOICE,
                InvoiceStatus.WAITING, AuditStatus.UNDER_REVIEW, ValidStatus.INVALID, 1);
        followUp.originInvoiceRecordId = getId();
        followUp.reopenRecordId = reopenId;
        return followUp;
    }

    public void completeBlue() {
        if (!canCompleteBlue()) {
            throw new IllegalStateException("The invoice is not ready to accept a blue result");
        }
        invoiceStatus = InvoiceStatus.COMPLETE;
    }

    public void auditPass(ApprovalRequest request) {
        if (getId() == null || getId() != request.getInvoiceId()) {
            throw InvoiceAuditErrorCode.INVALID_INPUT.failure();
        }
        if (invoiceType != InvoiceType.SPECIAL_INVOICE) {
            throw InvoiceAuditErrorCode.UNSUPPORTED_TYPE.failure();
        }
        if (reviewRound != request.getReviewRound()) {
            throw InvoiceAuditErrorCode.ROUND_CONFLICT.failure();
        }
        if (auditStatus != AuditStatus.UNDER_REVIEW || invoiceStatus != InvoiceStatus.WAITING) {
            throw InvoiceAuditErrorCode.STATE_CONFLICT.failure();
        }
        auditStatus = AuditStatus.REVIEW_PASS;
        registerEvent(new InvoiceApprovedEvent(UUID.randomUUID().toString(), applyFlowNo, request));
    }
}
