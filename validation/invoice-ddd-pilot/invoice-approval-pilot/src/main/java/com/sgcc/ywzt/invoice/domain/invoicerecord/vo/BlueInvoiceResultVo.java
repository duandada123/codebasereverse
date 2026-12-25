package com.sgcc.ywzt.invoice.domain.invoicerecord.vo;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceChangeRecord;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class BlueInvoiceResultVo {
    public enum Status { ACCEPTED, ALREADY_ACCEPTED, REVIEW_REQUIRED }
    public enum Reason {
        UNKNOWN_REQUEST, INCOMPLETE_COVERAGE, MISSING_TARGET, STALE_OWNERSHIP,
        INVALID_INVOICE_STATE, TICKET_BOUND_ELSEWHERE, REQUEST_HAS_ANOTHER_TICKET, FACT_CONTENT_CONFLICT
    }

    private final Status status;
    private final Reason reason;
    private final Long factId;
    private final Long invoiceRecordId;

    public static BlueInvoiceResultVo accepted(InvoiceChangeRecord fact, boolean replay) {
        return new BlueInvoiceResultVo(replay ? Status.ALREADY_ACCEPTED : Status.ACCEPTED, null,
                fact.getId(), fact.getInvoiceRecordId());
    }

    public static BlueInvoiceResultVo review(Reason reason) {
        return new BlueInvoiceResultVo(Status.REVIEW_REQUIRED, reason, null, null);
    }
}
