package com.sgcc.ywzt.invoice.domain.invoicerecord.repository;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceRecord;
import com.sinogale.jpa.support.BaseRepository;

import java.util.Optional;

public interface InvoiceRecordRepository extends BaseRepository<InvoiceRecord, Long> {
    Optional<InvoiceRecord> findByApplyFlowNo(String applyFlowNo);
}
