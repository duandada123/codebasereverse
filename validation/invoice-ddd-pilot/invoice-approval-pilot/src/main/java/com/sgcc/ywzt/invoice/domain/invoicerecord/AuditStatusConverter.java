package com.sgcc.ywzt.invoice.domain.invoicerecord;

import javax.persistence.AttributeConverter;

public class AuditStatusConverter implements AttributeConverter<AuditStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(AuditStatus status) {
        return status.getCode();
    }

    @Override
    public AuditStatus convertToEntityAttribute(Integer code) {
        return AuditStatus.of(code).orElseThrow(() -> new IllegalArgumentException("Unrecognized invoice code: " + code));
    }
}
