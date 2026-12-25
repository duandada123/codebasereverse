package com.sgcc.ywzt.invoice.domain.invoicerecord.repository;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceChangeRecord;
import com.sinogale.jpa.support.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InvoiceChangeRecordRepository extends BaseRepository<InvoiceChangeRecord, Long> {
    @Query("select f from InvoiceChangeRecord f where f.invoiceKind = 0 and "
            + "((f.sourceScope = :scope and f.channelInvoiceId = :ticket) or f.bindingId = :binding)")
    List<InvoiceChangeRecord> findBlueMatches(@Param("scope") String scope, @Param("ticket") String ticket,
                                              @Param("binding") long bindingId);

    @Query("select f from InvoiceChangeRecord f where f.invoiceKind = 1 and "
            + "((f.sourceScope = :scope and f.channelInvoiceId = :ticket) or f.reopenRecordId = :reopen "
            + "or f.originalBlueFactId = :original)")
    List<InvoiceChangeRecord> findRedMatches(@Param("scope") String scope, @Param("ticket") String ticket,
                                             @Param("reopen") long reopenId, @Param("original") long originalBlueId);
}
