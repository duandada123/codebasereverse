package com.sgcc.ywzt.invoice.domain.applyrecord.vo;

import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;
import com.sgcc.ywzt.invoice.domain.applyrecord.OrderApplyRecord;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public final class OrderApplyRecordVo {
    public enum Status { REGISTERED, ALREADY_REGISTERED }

    private final Status status;
    private final long registrationId;
    private final String makeOutAmount;
    private final String unMakeOutAmount;
    private final boolean invoiceableAmount;
    private final String ruleVersion;
    private final String sellerId;
    private final MakeOutStatus makeOutStatus;

    public OrderApplyRecordVo(OrderApplyRecord row, Status status) {
        this.status = status;
        this.registrationId = row.getId();
        this.makeOutAmount = row.getMakeOutAmount();
        this.unMakeOutAmount = row.getUnMakeOutAmount();
        this.invoiceableAmount = new BigDecimal(makeOutAmount).signum() > 0;
        this.ruleVersion = row.getRuleVersion();
        this.sellerId = row.getSellerId();
        this.makeOutStatus = row.getMakeOutStatus();
    }
}
