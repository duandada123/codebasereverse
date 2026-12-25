package com.sgcc.ywzt.invoice.domain.request.repository;

import com.sgcc.ywzt.invoice.domain.request.InvoiceResultBinding;
import com.sinogale.jpa.support.BaseRepository;

import java.util.Optional;

public interface InvoiceResultBindingRepository extends BaseRepository<InvoiceResultBinding, Long> {
    Optional<InvoiceResultBinding> findBySourceScopeAndChannelRequestRef(String sourceScope, String requestRef);
}
