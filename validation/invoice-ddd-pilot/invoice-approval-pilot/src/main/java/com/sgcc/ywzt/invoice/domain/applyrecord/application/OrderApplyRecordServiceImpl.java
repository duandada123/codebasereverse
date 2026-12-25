package com.sgcc.ywzt.invoice.domain.applyrecord.application;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationPlan;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyInvoiceItemRepository;
import com.sgcc.ywzt.invoice.domain.applyrecord.repository.OrderApplyRecordRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class OrderApplyRecordServiceImpl implements IOrderApplyRecordService {

    private final OrderApplyRecordRepository orderApplyRecordRepository;

    private final OrderApplyInvoiceItemRepository orderApplyInvoiceItemRepository;

    @Override
    public OrderApplyRecord createOrderApplyRecord(OrderApplyRecord record, RegistrationPlan plan, RegistrationRules rules) {
        OrderApplyRecord saved = this.orderApplyRecordRepository.saveAndFlush(record);
        plan.getAmountsByGoods().forEach((goodsCode, amount) ->
                this.orderApplyInvoiceItemRepository.save(new OrderApplyInvoiceItem(
                        saved.getId(), goodsCode, amount, rules.getGoodsRules().get(goodsCode))));
        this.orderApplyInvoiceItemRepository.flush();
        return saved;
    }
}
