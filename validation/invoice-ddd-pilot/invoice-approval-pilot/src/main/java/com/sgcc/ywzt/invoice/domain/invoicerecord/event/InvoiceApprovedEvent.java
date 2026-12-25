package com.sgcc.ywzt.invoice.domain.invoicerecord.event;

import com.sgcc.ywzt.invoice.domain.invoicerecord.model.ApprovalRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class InvoiceApprovedEvent {
    private final String operationId;
    private final String applyFlowNo;
    private final ApprovalRequest request;
}
