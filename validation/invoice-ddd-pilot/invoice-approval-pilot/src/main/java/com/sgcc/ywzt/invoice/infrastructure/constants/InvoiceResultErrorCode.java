package com.sgcc.ywzt.invoice.infrastructure.constants;

import com.sinogale.common.constants.BaseEnum;
import com.sinogale.common.exception.BusinessException;

public enum InvoiceResultErrorCode implements BaseEnum<InvoiceResultErrorCode> {
    INVALID_INPUT(20, "票据结果输入无效"),
    UNTRUSTED_SOURCE(21, "渠道来源或请求未获授权"),
    RETRY_REQUIRED(22, "并发承接结果尚未确定，请重试"),
    PERSISTENCE_FAILED(23, "票据结果未能持久化");

    private final int code;
    private final String message;

    InvoiceResultErrorCode(int code, String message) {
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
