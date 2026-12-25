package com.sgcc.ywzt.invoice.domain.applyrecord;

import com.sinogale.common.constants.BaseEnum;

import java.util.Optional;

public enum MakeOutStatus implements BaseEnum<MakeOutStatus> {
    NOT_MAKE_OUT(1, "未开票"),
    MAKING(2, "开票中"),
    HAS_MAKE_OUT(3, "已开票"),
    REMAKING(4, "重开中");

    private final Integer code;

    private final String name;

    MakeOutStatus(Integer code, String name) {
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

    public static Optional<MakeOutStatus> of(Integer code) {
        return Optional.ofNullable(BaseEnum.parseByCode(MakeOutStatus.class, code));
    }
}
