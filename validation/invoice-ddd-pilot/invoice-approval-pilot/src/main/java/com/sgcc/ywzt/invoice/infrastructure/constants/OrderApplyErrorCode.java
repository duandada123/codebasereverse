package com.sgcc.ywzt.invoice.infrastructure.constants;

import com.sinogale.common.constants.BaseEnum;
import com.sinogale.common.exception.BusinessException;

public enum OrderApplyErrorCode implements BaseEnum<OrderApplyErrorCode> {
    INVALID_INPUT(40, "交易登记输入无效"),
    SOURCE_FORBIDDEN(41, "交易来源无权登记该业务或组织"),
    RULES_MISSING(42, "未找到适用的登记规则"),
    PAYMENT_RULE_MISSING(43, "支付类型缺少可开配置"),
    SELLER_MISSING(44, "登记缺少销方配置"),
    GOODS_RULE_MISSING(45, "可开商品缺少税务配置"),
    TRADE_CONFLICT(46, "来源交易已使用不同内容登记"),
    RETRY_REQUIRED(47, "登记竞争结果尚未确定"),
    PERSISTENCE_FAILED(48, "交易登记未能持久化");

    private final int code;
    private final String message;

    OrderApplyErrorCode(int code, String message) {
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
