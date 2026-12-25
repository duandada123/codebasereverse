package com.sgcc.ywzt.invoice.domain.invoicerecord;

import javax.persistence.AttributeConverter;

public class InvoiceTypeConverter implements AttributeConverter<InvoiceType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(InvoiceType status) {
        return status.getCode();
    }

    @Override
    public InvoiceType convertToEntityAttribute(Integer code) {
        return InvoiceType.of(code).orElseThrow(() -> new IllegalArgumentException("Unrecognized invoice code: " + code));
    }
}
