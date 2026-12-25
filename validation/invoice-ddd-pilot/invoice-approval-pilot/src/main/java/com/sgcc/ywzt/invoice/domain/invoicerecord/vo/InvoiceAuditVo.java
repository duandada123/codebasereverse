package com.sgcc.ywzt.invoice.domain.invoicerecord.vo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class InvoiceAuditVo {
    private final long invoiceId;
    private final long decisionId;
    private final String eventId;

    public String getApprovalStatus() { return "REVIEW_PASS"; }
    public String getSubmissionStatusAtApproval() { return "PENDING"; }
}
