package com.sgcc.ywzt.invoice.domain.applyrecord;

import com.sgcc.ywzt.invoice.domain.applyrecord.converter.MakeOutStatusConverter;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationPlan;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationRules;
import com.sgcc.ywzt.invoice.domain.applyrecord.model.RegistrationTrade;
import com.sinogale.common.constants.ValidStatus;
import com.sinogale.jpa.converter.ValidStatusConverter;
import com.sinogale.jpa.support.BaseJpaAggregate;
import lombok.Getter;

import java.time.Instant;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Getter
@Entity
@Table(name = "order_apply_record", uniqueConstraints =
    @UniqueConstraint(name = "uk_order_source_trade", columnNames = {"biz_system_code", "trade_type_code", "trade_flow_no"}))
public class OrderApplyRecord extends BaseJpaAggregate {
    @Column(name = "active_invoice_id")
    private Long activeInvoiceId;
    @Column(name = "processing_generation", nullable = false)
    private long processingGeneration;
    @Convert(converter = MakeOutStatusConverter.class)
    @Column(name = "make_out_status", nullable = false)
    private MakeOutStatus makeOutStatus;
    @Column(name = "biz_system_code", length = 128, updatable = false)
    private String bizSystemCode;
    @Column(name = "trade_type_code", length = 128, updatable = false)
    private String tradeTypeCode;
    @Column(name = "trade_flow_no", length = 128, updatable = false)
    private String tradeFlowNo;
    @Column(name = "ou_code", length = 128, updatable = false)
    private String ouCode;
    @Column(name = "user_ref", length = 128, updatable = false)
    private String userRef;
    @Column(name = "trade_time", updatable = false)
    private Instant tradeTime;
    @Column(name = "currency_code", length = 128, updatable = false)
    private String currencyCode;
    @Convert(converter = ValidStatusConverter.class)
    @Column(name = "valid_status", nullable = false)
    private ValidStatus validStatus = ValidStatus.VALID;
    @Column(name = "rule_version", length = 128, updatable = false)
    private String ruleVersion;
    @Column(name = "seller_id", length = 128, updatable = false)
    private String sellerId;
    @Column(name = "seller_name", length = 128, updatable = false)
    private String sellerName;
    @Column(name = "make_out_amount", length = 512, updatable = false)
    private String makeOutAmount;
    @Column(name = "un_make_out_amount", length = 512, updatable = false)
    private String unMakeOutAmount;
    @Lob
    @Column(name = "source_payload", updatable = false)
    private String sourcePayload;
    @Lob
    @Column(name = "make_out_line_refs", updatable = false)
    private String makeOutLineRefs;

    protected OrderApplyRecord() {
    }

    public OrderApplyRecord(long activeInvoiceId, long processingGeneration) {
        if (activeInvoiceId <= 0 || processingGeneration <= 0) {
            throw new IllegalArgumentException("A current invoice and generation are required");
        }
        this.activeInvoiceId = activeInvoiceId;
        this.processingGeneration = processingGeneration;
        this.makeOutStatus = MakeOutStatus.MAKING;
    }

    public static OrderApplyRecord registered(String source, RegistrationTrade trade, RegistrationRules rules,
                                              RegistrationPlan plan, String payload, String eligibleRefs) {
        OrderApplyRecord record = new OrderApplyRecord();
        record.bizSystemCode = source;
        record.tradeTypeCode = trade.getTradeTypeCode();
        record.tradeFlowNo = trade.getTradeFlowNo();
        record.ouCode = trade.getOuCode();
        record.userRef = trade.getUserRef();
        record.tradeTime = trade.getTradeTime();
        record.currencyCode = trade.getCurrencyCode();
        record.ruleVersion = rules.getVersion();
        record.sellerId = rules.getSellerId();
        record.sellerName = rules.getSellerName();
        record.makeOutAmount = plan.getMakeOutAmount();
        record.unMakeOutAmount = plan.getUnMakeOutAmount();
        record.sourcePayload = payload;
        record.makeOutLineRefs = eligibleRefs;
        record.makeOutStatus = MakeOutStatus.NOT_MAKE_OUT;
        return record;
    }

    private boolean ownedBy(long invoiceId, long generation) {
        return activeInvoiceId != null && activeInvoiceId == invoiceId && processingGeneration == generation;
    }

    public boolean canPreview() {
        return validStatus == ValidStatus.VALID && makeOutStatus == MakeOutStatus.NOT_MAKE_OUT && activeInvoiceId == null;
    }

    public boolean canComplete(long invoiceId, long generation, boolean followUp) {
        return ownedBy(invoiceId, generation)
                && (makeOutStatus == MakeOutStatus.MAKING || (followUp && makeOutStatus == MakeOutStatus.REMAKING));
    }

    public void complete(long invoiceId, long generation, boolean followUp) {
        if (!canComplete(invoiceId, generation, followUp)) {
            throw new IllegalStateException("Order application is outside the active invoice generation");
        }
        makeOutStatus = MakeOutStatus.HAS_MAKE_OUT;
    }

    public boolean canTransferToFollowUp(long originalInvoiceId, long generation) {
        return ownedBy(originalInvoiceId, generation) && makeOutStatus == MakeOutStatus.HAS_MAKE_OUT;
    }

    public void transferToFollowUp(long originalInvoiceId, long generation, long newInvoiceId) {
        if (!canTransferToFollowUp(originalInvoiceId, generation)
                || newInvoiceId <= 0 || newInvoiceId == originalInvoiceId) {
            throw new IllegalStateException("The original invoice no longer owns this registration");
        }
        processingGeneration = Math.addExact(generation, 1);
        activeInvoiceId = newInvoiceId;
        makeOutStatus = MakeOutStatus.REMAKING;
    }
}
