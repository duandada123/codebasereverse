package com.sgcc.ywzt.invoice.domain.request;

import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_result_binding", uniqueConstraints = {
    @UniqueConstraint(name = "uk_result_request", columnNames = {"source_scope", "channel_request_ref"}),
    @UniqueConstraint(name = "uk_result_generation", columnNames = {"invoice_record_id", "processing_generation"})
})
public class InvoiceResultBinding extends BaseJpaAggregate {
    @Column(name = "source_scope", nullable = false, length = 128, updatable = false)
    private String sourceScope;
    @Column(name = "channel_request_ref", nullable = false, length = 128, updatable = false)
    private String channelRequestRef;
    @Column(name = "invoice_record_id", nullable = false, updatable = false)
    private long invoiceRecordId;
    @Column(name = "order_apply_id", nullable = false, updatable = false)
    private long orderApplyId;
    @Column(name = "processing_generation", nullable = false, updatable = false)
    private long processingGeneration;
    @Column(name = "full_coverage", nullable = false, updatable = false)
    private boolean fullCoverage;

    protected InvoiceResultBinding() {
    }

    public InvoiceResultBinding(String sourceScope, String channelRequestRef, long invoiceRecordId,
                                long orderApplyId, long processingGeneration, boolean fullCoverage) {
        this.sourceScope = InvoiceFaceDetails.requireIdentifier(sourceScope);
        this.channelRequestRef = InvoiceFaceDetails.requireIdentifier(channelRequestRef);
        if (invoiceRecordId <= 0 || orderApplyId <= 0 || processingGeneration <= 0) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        this.invoiceRecordId = invoiceRecordId;
        this.orderApplyId = orderApplyId;
        this.processingGeneration = processingGeneration;
        this.fullCoverage = fullCoverage;
    }
}
