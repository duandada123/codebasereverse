package com.sgcc.ywzt.invoice.domain.invoicerecord.dto;

import com.sgcc.ywzt.invoice.domain.invoicerecord.model.InvoiceFaceDetails;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoiceResultErrorCode;
import lombok.Getter;

@Getter
public final class BlueInvoiceResultDto {
    private final String channelRequestRef;
    private final String channelInvoiceId;
    private final InvoiceFaceDetails details;
    private final String deliveryId;

    public BlueInvoiceResultDto(String channelRequestRef, String channelInvoiceId,
                                    InvoiceFaceDetails details, String deliveryId) {
        this.channelRequestRef = InvoiceFaceDetails.requireIdentifier(channelRequestRef);
        this.channelInvoiceId = InvoiceFaceDetails.requireIdentifier(channelInvoiceId);
        if (details == null) {
            throw InvoiceResultErrorCode.INVALID_INPUT.failure();
        }
        this.details = details;
        this.deliveryId = deliveryId;
    }
}
