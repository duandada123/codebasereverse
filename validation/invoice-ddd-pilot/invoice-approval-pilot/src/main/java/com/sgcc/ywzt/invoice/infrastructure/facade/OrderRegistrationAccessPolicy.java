package com.sgcc.ywzt.invoice.infrastructure.facade;

public interface OrderRegistrationAccessPolicy {
    // Verify the caller's trade and organization scope and return its trusted source identity.
    String requireSource(String tradeTypeCode, String ouCode);
}
