package com.sgcc.ywzt.invoice.domain.applyrecord.converter;

import com.sgcc.ywzt.invoice.domain.applyrecord.MakeOutStatus;

import javax.persistence.AttributeConverter;

public class MakeOutStatusConverter implements AttributeConverter<MakeOutStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(MakeOutStatus status) {
        return status.getCode();
    }

    @Override
    public MakeOutStatus convertToEntityAttribute(Integer code) {
        return MakeOutStatus.of(code).orElseThrow(() -> new IllegalArgumentException("Unrecognized invoice code: " + code));
    }
}
