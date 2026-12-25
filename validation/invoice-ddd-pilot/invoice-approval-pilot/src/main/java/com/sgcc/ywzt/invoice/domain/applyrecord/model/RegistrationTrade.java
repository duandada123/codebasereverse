package com.sgcc.ywzt.invoice.domain.applyrecord.model;

import com.sgcc.ywzt.invoice.infrastructure.constants.OrderApplyErrorCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Getter
public final class RegistrationTrade {
    private static final Pattern DECIMAL = Pattern.compile("[0-9]+(\\.[0-9]+)?");

    private final String tradeTypeCode;
    private final String tradeFlowNo;
    private final String ouCode;
    private final String userRef;
    private final Instant tradeTime;
    private final String currencyCode;
    private final List<Payment> payments;

    public RegistrationTrade(String tradeTypeCode, String tradeFlowNo, String ouCode, String userRef,
                             Instant tradeTime, String currencyCode, List<Payment> payments) {
        this.tradeTypeCode = requireIdentifier(tradeTypeCode);
        this.tradeFlowNo = requireIdentifier(tradeFlowNo);
        this.ouCode = requireIdentifier(ouCode);
        this.userRef = requireIdentifier(userRef);
        this.currencyCode = requireIdentifier(currencyCode);
        if (tradeTime == null || payments == null || payments.isEmpty()) {
            throw OrderApplyErrorCode.INVALID_INPUT.failure();
        }
        this.tradeTime = tradeTime;
        Set<String> refs = new HashSet<>();
        List<Payment> ordered = new ArrayList<>(payments.size());
        for (Payment payment : payments) {
            if (payment == null || !refs.add(payment.getLineRef())) {
                throw OrderApplyErrorCode.INVALID_INPUT.failure();
            }
            ordered.add(payment);
        }
        ordered.sort(Comparator.comparing(Payment::getLineRef));
        this.payments = Collections.unmodifiableList(ordered);
    }

    public static String requireIdentifier(String value) {
        if (value == null || value.isEmpty() || value.length() > 128 || !value.equals(value.trim())) {
            throw OrderApplyErrorCode.INVALID_INPUT.failure();
        }
        return value;
    }

    static String normalizeDecimal(String value) {
        if (value == null || value.length() > 128 || !DECIMAL.matcher(value).matches()) {
            throw OrderApplyErrorCode.INVALID_INPUT.failure();
        }
        return new BigDecimal(value).stripTrailingZeros().toPlainString();
    }

    @Getter
    public static final class Payment {
        private final String lineRef;
        private final String payTypeCode;
        private final String goodsCode;
        private final String amount;

        public Payment(String lineRef, String payTypeCode, String goodsCode, String amount) {
            this.lineRef = requireIdentifier(lineRef);
            this.payTypeCode = requireIdentifier(payTypeCode);
            this.goodsCode = requireIdentifier(goodsCode);
            this.amount = normalizeDecimal(amount);
            if (amountValue().signum() <= 0) {
                throw OrderApplyErrorCode.INVALID_INPUT.failure();
            }
        }

        BigDecimal amountValue() { return new BigDecimal(amount); }
    }
}
