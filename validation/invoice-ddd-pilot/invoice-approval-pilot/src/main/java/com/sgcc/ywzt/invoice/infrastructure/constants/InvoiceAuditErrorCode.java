package com.sgcc.ywzt.invoice.infrastructure.constants;

import com.sinogale.common.constants.BaseEnum;
import com.sinogale.common.exception.BusinessException;

public enum InvoiceAuditErrorCode implements BaseEnum<InvoiceAuditErrorCode> {
    INVALID_INPUT(1, "审核请求参数无效"),
    NOT_FOUND(2, "发票申请不存在"),
    FORBIDDEN(3, "无权审核该申请"),
    UNSUPPORTED_TYPE(4, "该票种不适用人工审核"),
    STATE_CONFLICT(5, "申请不在待审办理状态"),
    ROUND_CONFLICT(6, "审核轮次已变化"),
    IDEMPOTENCY_CONFLICT(7, "请求键已用于不同载荷"),
    CONCURRENT_APPROVAL(8, "审核状态已被并发更新"),
    PERSISTENCE_FAILED(9, "审核未能持久化");

    private final int code;
    private final String message;

    InvoiceAuditErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() { return code; }
    public String getName() { return message; }

    public BusinessException failure() {
        return new BusinessException(this);
    }

    public BusinessException failure(Throwable cause) {
        BusinessException exception = failure();
        exception.initCause(cause);
        return exception;
    }
}
