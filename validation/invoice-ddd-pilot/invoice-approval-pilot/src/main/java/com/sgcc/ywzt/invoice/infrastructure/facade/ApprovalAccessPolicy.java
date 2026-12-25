package com.sgcc.ywzt.invoice.infrastructure.facade;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;

public interface ApprovalAccessPolicy {
    String currentActorId();

    // Check the current actor's authority and object scope for both approval and replay.
    void requireAccess(String actorId, InvoiceRecord invoice);
}
