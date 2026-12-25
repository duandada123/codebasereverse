package com.sgcc.ywzt.invoice.domain.invoicerecord.repository;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceReopenRecord;
import com.sinogale.jpa.support.BaseRepository;

import java.util.Optional;

public interface InvoiceReopenRecordRepository extends BaseRepository<InvoiceReopenRecord, Long> {
    Optional<InvoiceReopenRecord> findBySourceScopeAndChannelRequestRef(String sourceScope, String requestRef);
    Optional<InvoiceReopenRecord> findByReopenRequestId(String reopenRequestId);
}
