package com.sgcc.ywzt.invoice.infrastructure.facade;

public interface InvoiceResultSourcePolicy {
    // Resolve the trusted caller's source scope and check access to this request reference.
    String requireSourceScope(String channelRequestRef);
}
