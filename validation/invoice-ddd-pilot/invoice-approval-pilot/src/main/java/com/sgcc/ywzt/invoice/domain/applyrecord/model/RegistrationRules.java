package com.sgcc.ywzt.invoice.domain.applyrecord.model;

import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
public final class RegistrationRules {
    private final String version;
    private final String sellerId;
    private final String sellerName;
    private final Map<String, Boolean> paymentFlags;
    private final Map<String, GoodsRule> goodsRules;

    public RegistrationRules(String version, String sellerId, String sellerName,
                             Map<String, Boolean> paymentFlags, Map<String, GoodsRule> goodsRules) {
        this.version = RegistrationTrade.requireIdentifier(version);
        if (sellerId == null || sellerId.trim().isEmpty() || sellerName == null || sellerName.trim().isEmpty()) {
            throw OrderApplyErrorCode.SELLER_MISSING.failure();
        }
        this.sellerId = RegistrationTrade.requireIdentifier(sellerId);
        this.sellerName = RegistrationTrade.requireIdentifier(sellerName);
        this.paymentFlags = Collections.unmodifiableMap(new HashMap<>(paymentFlags));
        this.goodsRules = Collections.unmodifiableMap(new HashMap<>(goodsRules));
    }

    @Getter
    public static final class GoodsRule {
        private final String taxCategoryCode;
        private final String taxRate;

        public GoodsRule(String taxCategoryCode, String taxRate) {
            this.taxCategoryCode = RegistrationTrade.requireIdentifier(taxCategoryCode);
            this.taxRate = RegistrationTrade.normalizeDecimal(taxRate);
        }
    }
}
