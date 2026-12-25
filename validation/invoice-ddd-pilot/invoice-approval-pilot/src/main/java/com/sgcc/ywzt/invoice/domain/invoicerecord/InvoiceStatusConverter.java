package com.sgcc.ywzt.invoice.domain.invoicerecord;

import javax.persistence.AttributeConverter;

public class InvoiceStatusConverter implements AttributeConverter<InvoiceStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(InvoiceStatus status) {
        return status.getCode();
    }

    @Override
    public InvoiceStatus convertToEntityAttribute(Integer code) {
        return InvoiceStatus.of(code).orElseThrow(() -> new IllegalArgumentException("Unrecognized invoice code: " + code));
    }
}
