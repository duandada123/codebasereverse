package com.sgcc.ywzt.invoice.infrastructure.facade;

public interface InvoicePreviewAccessPolicy {
    // Check both operation permission and the current actor's registration scope.
    void requireCreate(long registrationId);

    // Check the current actor's scope for both the saved preview and its registration.
    void requireRead(long previewId, long registrationId);
}
