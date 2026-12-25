package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "invoice_preview_item", uniqueConstraints =
    @UniqueConstraint(name = "uk_preview_item_goods", columnNames = {"preview_id", "goods_code"}))
public class InvoicePreviewItem extends BaseJpaAggregate {
    @Column(name = "preview_id", nullable = false, updatable = false)
    private long previewId;
    @Column(name = "goods_code", nullable = false, length = 128, updatable = false)
    private String goodsCode;
    @Column(name = "amount", nullable = false, length = 512, updatable = false)
    private String amount;
    @Column(name = "tax_category_code", nullable = false, length = 128, updatable = false)
    private String taxCategoryCode;
    @Column(name = "tax_rate", nullable = false, length = 128, updatable = false)
    private String taxRate;

    protected InvoicePreviewItem() {
    }

    public InvoicePreviewItem(long previewId, OrderApplyInvoiceItem item) {
        this.previewId = previewId;
        this.goodsCode = item.getGoodsCode();
        this.amount = item.getAmount();
        this.taxCategoryCode = item.getTaxCategoryCode();
        this.taxRate = item.getTaxRate();
    }
}
