package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sinogale.common.constants.BaseEnum;

import java.util.Optional;

public enum InvoiceStatus implements BaseEnum<InvoiceStatus> {
    WAITING(1, "开票中"),
    COMPLETE(2, "开票完成"),
    MAKING_RED(3, "冲红中"),
    DISCARD(4, "冲红完成"),
    MAKE_OUT_FAIL(5, "开票失败"),
    DISCARD_FAIL(6, "冲红失败"),
    CANCEL(7, "已取消"),
    REJECT(8, "已作废");

    private final Integer code;

    private final String name;

    InvoiceStatus(Integer code, String name) {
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

    public static Optional<InvoiceStatus> of(Integer code) {
        return Optional.ofNullable(BaseEnum.parseByCode(InvoiceStatus.class, code));
    }
}
