package com.sgcc.ywzt.invoice.domain.applyrecord.model;

import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
public final class RegistrationPlan {
    private final String makeOutAmount;
    private final String unMakeOutAmount;
    private final List<String> makeOutLineRefs;
    private final Map<String, BigDecimal> amountsByGoods;

    private RegistrationPlan(BigDecimal invoiceable, BigDecimal excluded, List<String> eligible,
                             Map<String, BigDecimal> grouped) {
        this.makeOutAmount = invoiceable.stripTrailingZeros().toPlainString();
        this.unMakeOutAmount = excluded.stripTrailingZeros().toPlainString();
        this.makeOutLineRefs = Collections.unmodifiableList(eligible);
        this.amountsByGoods = Collections.unmodifiableMap(grouped);
    }

    public static RegistrationPlan calculate(RegistrationTrade trade, RegistrationRules rules) {
        BigDecimal excluded = BigDecimal.ZERO;
        List<String> eligible = new ArrayList<>();
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();

        for (RegistrationTrade.Payment payment : trade.getPayments()) {
            Boolean invoiceable = rules.getPaymentFlags().get(payment.getPayTypeCode());
            if (invoiceable == null) {
                throw OrderApplyErrorCode.PAYMENT_RULE_MISSING.failure();
            }
            if (!invoiceable) {
                excluded = excluded.add(payment.amountValue());
                continue;
            }
            if (rules.getGoodsRules().get(payment.getGoodsCode()) == null) {
                throw OrderApplyErrorCode.GOODS_RULE_MISSING.failure();
            }
            grouped.merge(payment.getGoodsCode(), payment.amountValue(), BigDecimal::add);
            eligible.add(payment.getLineRef());
        }

        BigDecimal invoiceable = grouped.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return new RegistrationPlan(invoiceable, excluded, eligible, grouped);
    }
}
