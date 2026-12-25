package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyInvoiceItem;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import com.sgcc.ywzt.invoice.infrastructure.constants.InvoicePreviewErrorCode;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Table;

@Getter
@Entity
@Table(name = "invoice_preview")
public class InvoicePreview extends BaseJpaAggregate {
    public static final int BUYER_NAME_LIMIT = 128;

    @Column(name = "registration_id", nullable = false, updatable = false)
    private long registrationId;
    @Convert(converter = InvoiceTypeConverter.class)
    @Column(name = "invoice_type", nullable = false, updatable = false)
    private InvoiceType invoiceType;
    @Column(name = "buyer_name", nullable = false, length = BUYER_NAME_LIMIT, updatable = false)
    private String buyerName;
    @Column(name = "seller_id", nullable = false, length = 128, updatable = false)
    private String sellerId;
    @Column(name = "seller_name", nullable = false, length = 128, updatable = false)
    private String sellerName;
    @Column(name = "rule_version", nullable = false, length = 128, updatable = false)
    private String ruleVersion;
    @Column(name = "currency_code", nullable = false, length = 128, updatable = false)
    private String currencyCode;
    @Column(name = "amount", nullable = false, length = 512, updatable = false)
    private String amount;

    protected InvoicePreview() {
    }

    public InvoicePreview(OrderApplyRecord registration, InvoiceType invoiceType, String buyerName,
                          List<OrderApplyInvoiceItem> items) {
        BigDecimal registeredAmount = amountOf(registration.getMakeOutAmount());
        if (registeredAmount.signum() == 0) {
            throw InvoicePreviewErrorCode.NO_INVOICEABLE_AMOUNT.failure();
        }
        BigDecimal itemTotal = BigDecimal.ZERO;
        for (OrderApplyInvoiceItem item : items) {
            BigDecimal itemAmount = amountOf(item.getAmount());
            if (itemAmount.signum() == 0 || item.getOrderApplyRecordId() != registration.getId()) {
                throw InvoicePreviewErrorCode.INVALID_SNAPSHOT.failure();
            }
            itemTotal = itemTotal.add(itemAmount);
        }
        if (registeredAmount.compareTo(itemTotal) != 0 || registration.getSellerId() == null
                || registration.getSellerName() == null || registration.getRuleVersion() == null
                || registration.getCurrencyCode() == null) {
            throw InvoicePreviewErrorCode.INVALID_SNAPSHOT.failure();
        }

        this.registrationId = registration.getId();
        this.invoiceType = invoiceType;
        this.buyerName = buyerName;
        this.sellerId = registration.getSellerId();
        this.sellerName = registration.getSellerName();
        this.ruleVersion = registration.getRuleVersion();
        this.currencyCode = registration.getCurrencyCode();
        this.amount = registration.getMakeOutAmount();
    }

    private static BigDecimal amountOf(String amount) {
        try {
            if (amount != null) {
                BigDecimal value = new BigDecimal(amount);
                if (value.signum() >= 0) {
                    return value;
                }
            }
        } catch (NumberFormatException failure) {
            throw InvoicePreviewErrorCode.INVALID_SNAPSHOT.failure(failure);
        }
        throw InvoicePreviewErrorCode.INVALID_SNAPSHOT.failure();
    }
}
