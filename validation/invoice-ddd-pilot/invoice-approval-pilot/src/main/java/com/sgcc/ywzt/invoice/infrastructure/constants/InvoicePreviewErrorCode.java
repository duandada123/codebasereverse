package com.sgcc.ywzt.invoice.infrastructure.constants;

import com.sinogale.common.constants.BaseEnum;
import com.sinogale.common.exception.BusinessException;

public enum InvoicePreviewErrorCode implements BaseEnum<InvoicePreviewErrorCode> {
    INVALID_INPUT(50, "开票预览输入无效"),
    NOT_ACCESSIBLE(51, "未找到可访问的登记或预览"),
    REGISTRATION_INELIGIBLE(52, "登记当前不可预览"),
    NO_INVOICEABLE_AMOUNT(53, "登记没有可开金额"),
    INVALID_SNAPSHOT(54, "登记的可开金额或项目快照不完整"),
    PERSISTENCE_FAILED(55, "开票预览未能持久化");

    private final int code;
    private final String message;

    InvoicePreviewErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() { return code; }
    public String getName() { return message; }

    public BusinessException failure() { return new BusinessException(this); }

    public BusinessException failure(Throwable cause) {
        BusinessException failure = failure();
        failure.initCause(cause);
        return failure;
    }
}
