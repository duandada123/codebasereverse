package com.sgcc.ywzt.invoice.domain.invoicerecord.vo;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceReopenRecord;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class InvoiceReopenVo {
    public enum Status { RED_CONFIRMED, ALREADY_CONFIRMED, FOLLOW_UP_CREATED, ALREADY_CREATED, REVIEW_REQUIRED }
    public enum Reason {
        UNKNOWN_REQUEST, ORIGINAL_MISMATCH, INVALID_ORIGINAL_STATE, FACT_CONFLICT,
        RED_NOT_CONFIRMED, STALE_OWNERSHIP, FOLLOW_UP_FLOW_CONFLICT
    }

    private final Status status;
    private final Reason reason;
    private final InvoiceReopenRecord.Stage stage;
    private final Long redFactId;
    private final Long followUpInvoiceId;

    public static InvoiceReopenVo progress(Status status, InvoiceReopenRecord request) {
        return new InvoiceReopenVo(status, null, request.getProcessState(),
                request.getRedFactId(), request.getFollowUpInvoiceId());
    }

    public static InvoiceReopenVo review(Reason reason) {
        return new InvoiceReopenVo(Status.REVIEW_REQUIRED, reason, null, null, null);
    }
}
