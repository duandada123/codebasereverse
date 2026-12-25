package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_reopen_record", uniqueConstraints = {
    @UniqueConstraint(name = "uk_reopen_id", columnNames = "reopen_request_id"),
    @UniqueConstraint(name = "uk_reopen_channel", columnNames = {"source_scope", "channel_request_ref"})
})
public class InvoiceReopenRecord extends BaseJpaAggregate {
    public enum Stage { WAITING_RED, RED_CONFIRMED_PENDING, FOLLOW_UP_CREATED }

    @Column(name = "reopen_request_id", nullable = false, length = 128, updatable = false)
    private String reopenRequestId;
    @Column(name = "source_scope", nullable = false, length = 128, updatable = false)
    private String sourceScope;
    @Column(name = "channel_request_ref", nullable = false, length = 128, updatable = false)
    private String channelRequestRef;
    @Column(name = "original_blue_fact_id", nullable = false, updatable = false)
    private long originalBlueFactId;
    @Column(name = "original_invoice_id", nullable = false, updatable = false)
    private long originalInvoiceId;
    @Column(name = "order_apply_id", nullable = false, updatable = false)
    private long orderApplyId;
    @Column(name = "processing_generation", nullable = false, updatable = false)
    private long processingGeneration;
    @Column(name = "follow_up_apply_flow_no", nullable = false, length = 128, updatable = false)
    private String followUpApplyFlowNo;
    @Enumerated(EnumType.STRING)
    @Column(name = "process_state", nullable = false, length = 24)
    private Stage processState;
    @Column(name = "red_fact_id")
    private Long redFactId;
    @Column(name = "follow_up_invoice_id")
    private Long followUpInvoiceId;

    protected InvoiceReopenRecord() {
    }

    public InvoiceReopenRecord(String reopenRequestId, String channelRequestRef, InvoiceChangeRecord originalBlue,
                               long orderApplyId, String followUpApplyFlowNo) {
        if (originalBlue == null || originalBlue.getId() == null
                || originalBlue.getInvoiceKind() != InvoiceChangeRecord.BLUE_TICKET || orderApplyId <= 0
                || originalBlue.getProcessingGeneration() == Long.MAX_VALUE) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        this.reopenRequestId = InvoiceFaceDetails.requireIdentifier(reopenRequestId);
        this.sourceScope = originalBlue.getSourceScope();
        this.channelRequestRef = InvoiceFaceDetails.requireIdentifier(channelRequestRef);
        this.originalBlueFactId = originalBlue.getId();
        this.originalInvoiceId = originalBlue.getInvoiceRecordId();
        this.processingGeneration = originalBlue.getProcessingGeneration();
        this.orderApplyId = orderApplyId;
        this.followUpApplyFlowNo = InvoiceFaceDetails.requireIdentifier(followUpApplyFlowNo);
        this.processState = Stage.WAITING_RED;
    }

    public void confirmRed(long factId) {
        if (processState != Stage.WAITING_RED || factId <= 0) {
            throw new IllegalStateException("Reopen request is outside the red confirmation step");
        }
        redFactId = factId;
        processState = Stage.RED_CONFIRMED_PENDING;
    }

    public void recordFollowUp(long invoiceId) {
        if (processState != Stage.RED_CONFIRMED_PENDING || invoiceId <= 0) {
            throw new IllegalStateException("Reopen request is outside the follow-up step");
        }
        followUpInvoiceId = invoiceId;
        processState = Stage.FOLLOW_UP_CREATED;
    }
}
