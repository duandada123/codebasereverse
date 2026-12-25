package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.domain.request.InvoiceResultBinding;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_change_record", uniqueConstraints = {
    @UniqueConstraint(name = "uk_invoice_ticket", columnNames = {"source_scope", "invoice_kind", "channel_invoice_id"}),
    @UniqueConstraint(name = "uk_blue_binding", columnNames = "binding_id"),
    @UniqueConstraint(name = "uk_red_reopen", columnNames = "reopen_record_id"),
    @UniqueConstraint(name = "uk_red_original", columnNames = "original_blue_fact_id")
})
public class InvoiceChangeRecord extends BaseJpaAggregate {
    public static final int BLUE_TICKET = 0;
    public static final int RED_TICKET = 1;

    @Column(name = "source_scope", nullable = false, length = 128)
    private String sourceScope;
    @Column(name = "channel_invoice_id", nullable = false, length = 128)
    private String channelInvoiceId;
    @Column(name = "binding_id")
    private Long bindingId;
    @Column(name = "reopen_record_id")
    private Long reopenRecordId;
    @Column(name = "original_blue_fact_id")
    private Long originalBlueFactId;
    @Column(name = "invoice_record_id", nullable = false)
    private long invoiceRecordId;
    @Column(name = "processing_generation", nullable = false)
    private long processingGeneration;
    @Column(name = "invoice_kind", nullable = false)
    private int invoiceKind;
    @Embedded
    private InvoiceFaceDetails details;

    protected InvoiceChangeRecord() {
    }

    public InvoiceChangeRecord(InvoiceResultBinding binding, String channelInvoiceId, InvoiceFaceDetails details) {
        this.sourceScope = binding.getSourceScope();
        this.channelInvoiceId = InvoiceFaceDetails.requireIdentifier(channelInvoiceId);
        this.bindingId = binding.getId();
        this.invoiceRecordId = binding.getInvoiceRecordId();
        this.processingGeneration = binding.getProcessingGeneration();
        this.invoiceKind = BLUE_TICKET;
        this.details = Objects.requireNonNull(details);
    }

    public static InvoiceChangeRecord red(InvoiceReopenRecord request, String channelInvoiceId,
                                          InvoiceFaceDetails details) {
        InvoiceChangeRecord fact = new InvoiceChangeRecord();
        fact.sourceScope = request.getSourceScope();
        fact.channelInvoiceId = InvoiceFaceDetails.requireIdentifier(channelInvoiceId);
        fact.reopenRecordId = Objects.requireNonNull(request.getId());
        fact.originalBlueFactId = request.getOriginalBlueFactId();
        fact.invoiceRecordId = request.getOriginalInvoiceId();
        fact.processingGeneration = request.getProcessingGeneration();
        fact.invoiceKind = RED_TICKET;
        fact.details = Objects.requireNonNull(details);
        return fact;
    }
}
