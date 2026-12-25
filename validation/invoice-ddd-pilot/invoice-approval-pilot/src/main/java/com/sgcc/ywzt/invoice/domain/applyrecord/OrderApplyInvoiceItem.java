package com.sgcc.ywzt.invoice.domain.applyrecord;

import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import java.math.BigDecimal;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "order_apply_invoice_item", uniqueConstraints =
    @UniqueConstraint(name = "uk_order_item_goods", columnNames = {"order_apply_record_id", "goods_code"}))
public class OrderApplyInvoiceItem extends BaseJpaAggregate {
    @Column(name = "order_apply_record_id", nullable = false, updatable = false)
    private long orderApplyRecordId;
    @Column(name = "goods_code", nullable = false, length = 128, updatable = false)
    private String goodsCode;
    @Column(name = "amount", nullable = false, length = 512, updatable = false)
    private String amount;
    @Column(name = "tax_category_code", nullable = false, length = 128, updatable = false)
    private String taxCategoryCode;
    @Column(name = "tax_rate", nullable = false, length = 128, updatable = false)
    private String taxRate;

    protected OrderApplyInvoiceItem() {
    }

    public OrderApplyInvoiceItem(long orderApplyRecordId, String goodsCode, BigDecimal amount,
                                 RegistrationRules.GoodsRule rule) {
        this.orderApplyRecordId = orderApplyRecordId;
        this.goodsCode = goodsCode;
        this.amount = amount.stripTrailingZeros().toPlainString();
        this.taxCategoryCode = rule.getTaxCategoryCode();
        this.taxRate = rule.getTaxRate();
    }
}
