package com.sgcc.ywzt.invoice;

import com.sgcc.ywzt.invoice.infrastructure.constants.InvoicePreviewErrorCode;
import com.sgcc.ywzt.invoice.infrastructure.facade.InvoicePreviewAccessPolicy;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

final class PreviewTestAccess implements InvoicePreviewAccessPolicy {
    private final ThreadLocal<Boolean> authenticated = new ThreadLocal<>();
    final Set<Long> registrations = ConcurrentHashMap.newKeySet();
    final Set<Long> previews = ConcurrentHashMap.newKeySet();
    boolean createAllowed;
    boolean readAllowed;

    void authenticate() { authenticated.set(true); }
    void clearIdentity() { authenticated.remove(); }

    void reset() {
        clearIdentity();
        registrations.clear();
        previews.clear();
        createAllowed = true;
        readAllowed = true;
    }

    @Override
    public void requireCreate(long registrationId) {
        if (!Boolean.TRUE.equals(authenticated.get()) || !createAllowed || !registrations.contains(registrationId)) {
            throw InvoicePreviewErrorCode.NOT_ACCESSIBLE.failure();
        }
    }

    @Override
    public void requireRead(long previewId, long registrationId) {
        if (!Boolean.TRUE.equals(authenticated.get()) || !readAllowed
                || !previews.contains(previewId) || !registrations.contains(registrationId)) {
            throw InvoicePreviewErrorCode.NOT_ACCESSIBLE.failure();
        }
    }
}
