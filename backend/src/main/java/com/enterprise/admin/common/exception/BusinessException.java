package com.enterprise.admin.common.exception;

import com.enterprise.admin.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常，由业务规则校验失败时抛出。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务状态码 */
    private final Integer code;

    /**
     * 使用通用业务错误码构造异常。
     *
     * @param message 提示信息
     */
    public BusinessException(String message) {
        this(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    /**
     * 使用预定义状态码构造异常。
     *
     * @param resultCode 状态码枚举
     */
    public BusinessException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMessage());
    }

    /**
     * 使用指定状态码构造异常。
     *
     * @param code    状态码
     * @param message 提示信息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
