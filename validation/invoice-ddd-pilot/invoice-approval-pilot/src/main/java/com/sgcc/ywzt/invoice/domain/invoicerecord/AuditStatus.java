package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sinogale.common.constants.BaseEnum;

import java.util.Optional;

public enum AuditStatus implements BaseEnum<AuditStatus> {
    UNDER_REVIEW(1, "待审核"),
    REVIEW_PASS(2, "审核通过"),
    REVIEW_REJECT(3, "审核驳回");

    private final Integer code;

    private final String name;

    AuditStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public static Optional<AuditStatus> of(Integer code) {
        return Optional.ofNullable(BaseEnum.parseByCode(AuditStatus.class, code));
    }
}
