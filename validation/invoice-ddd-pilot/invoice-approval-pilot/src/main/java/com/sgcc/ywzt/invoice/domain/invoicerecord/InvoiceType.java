package com.sgcc.ywzt.invoice.domain.invoicerecord;

import com.sinogale.common.constants.BaseEnum;

import java.util.Optional;

public enum InvoiceType implements BaseEnum<InvoiceType> {
    SPECIAL_INVOICE(0, "增值税纸质专票"),
    PLAIN_INVOICE(2, "普通发票"),
    ELECTRONIC_INVOICE(51, "增值税电子普票");

    private final Integer code;

    private final String name;

    InvoiceType(Integer code, String name) {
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

    public static Optional<InvoiceType> of(Integer code) {
        return Optional.ofNullable(BaseEnum.parseByCode(InvoiceType.class, code));
    }
}
