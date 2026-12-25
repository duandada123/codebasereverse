package com.sgcc.ywzt.invoice.domain.invoicerecord.repository;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceAuditRecord;
import com.sinogale.jpa.support.BaseRepository;

import java.util.Optional;

public interface InvoiceAuditRecordRepository extends BaseRepository<InvoiceAuditRecord, Long> {
    Optional<InvoiceAuditRecord> findByScopeHash(String scopeHash);
}
