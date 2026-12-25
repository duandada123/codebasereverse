package com.sgcc.ywzt.invoice.domain.invoicerecord.vo;

import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreview;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoicePreviewItem;
import com.sgcc.ywzt.invoice.domain.invoicerecord.InvoiceType;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public final class InvoicePreviewVo {
    private final long previewId;
    private final long registrationId;
    private final InvoiceType invoiceType;
    private final String buyerName;
    private final String sellerId;
    private final String sellerName;
    private final String ruleVersion;
    private final String currencyCode;
    private final String amount;
    private final List<Item> items;

    public InvoicePreviewVo(InvoicePreview preview, List<InvoicePreviewItem> items) {
        this.previewId = preview.getId();
        this.registrationId = preview.getRegistrationId();
        this.invoiceType = preview.getInvoiceType();
        this.buyerName = preview.getBuyerName();
        this.sellerId = preview.getSellerId();
        this.sellerName = preview.getSellerName();
        this.ruleVersion = preview.getRuleVersion();
        this.currencyCode = preview.getCurrencyCode();
        this.amount = preview.getAmount();
        this.items = Collections.unmodifiableList(items.stream().map(Item::new).collect(Collectors.toList()));
    }

    public String getStyle() { return "PREVIEW"; }

    @Getter
    public static final class Item {
        private final String goodsCode;
        private final String amount;
        private final String taxCategoryCode;
        private final String taxRate;

        private Item(InvoicePreviewItem item) {
            this.goodsCode = item.getGoodsCode();
            this.amount = item.getAmount();
            this.taxCategoryCode = item.getTaxCategoryCode();
            this.taxRate = item.getTaxRate();
        }
    }
}
