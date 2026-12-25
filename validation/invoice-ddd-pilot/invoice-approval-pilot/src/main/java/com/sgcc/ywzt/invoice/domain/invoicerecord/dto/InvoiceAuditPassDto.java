package com.sgcc.ywzt.invoice.domain.invoicerecord.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class InvoiceAuditPassDto {
    private final long invoiceId;
    private final long reviewRound;
    private final String requestKey;
}
