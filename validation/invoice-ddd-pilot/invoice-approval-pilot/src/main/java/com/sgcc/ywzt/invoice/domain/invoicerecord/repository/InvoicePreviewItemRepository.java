package com.sgcc.ywzt.invoice.domain.invoicerecord.repository;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreviewItem;
import com.sinogale.jpa.support.BaseRepository;

import java.util.List;

public interface InvoicePreviewItemRepository extends BaseRepository<InvoicePreviewItem, Long> {
    List<InvoicePreviewItem> findByPreviewIdOrderByGoodsCode(long previewId);
}
