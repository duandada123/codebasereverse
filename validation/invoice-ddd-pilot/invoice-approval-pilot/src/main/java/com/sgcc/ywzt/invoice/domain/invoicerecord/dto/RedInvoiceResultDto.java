package com.sgcc.ywzt.invoice.domain.invoicerecord.dto;

import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import lombok.Getter;

@Getter
public final class RedInvoiceResultDto {
    private final String channelRequestRef;
    private final String channelInvoiceId;
    private final String originalChannelInvoiceId;
    private final InvoiceFaceDetails details;

    public RedInvoiceResultDto(String channelRequestRef, String channelInvoiceId,
                                   String originalChannelInvoiceId, InvoiceFaceDetails details) {
        this.channelRequestRef = InvoiceFaceDetails.requireIdentifier(channelRequestRef);
        this.channelInvoiceId = InvoiceFaceDetails.requireIdentifier(channelInvoiceId);
        this.originalChannelInvoiceId = InvoiceFaceDetails.requireIdentifier(originalChannelInvoiceId);
        if (details == null) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        this.details = details;
    }
}
