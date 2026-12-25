package com.sgcc.ywzt.invoice.domain.applyrecord.repository;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sinogale.jpa.support.BaseRepository;

import java.util.List;

public interface OrderApplyInvoiceItemRepository extends BaseRepository<OrderApplyInvoiceItem, Long> {
    List<OrderApplyInvoiceItem> findByOrderApplyRecordIdOrderByGoodsCode(long orderApplyRecordId);
}
