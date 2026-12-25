package com.sgcc.ywzt.invoice.infrastructure.facade;

public interface ReopenContinuationAccessPolicy {
    // Authorize the internal caller for this registered reopen request.
    void requireAccess(String reopenRequestId);
}
