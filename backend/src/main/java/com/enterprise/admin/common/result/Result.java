package com.enterprise.admin.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回体。
 *
 * @param <T> 业务数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 状态码，200 表示成功 */
    private Integer code;

    /** 提示信息，可直接展示给用户 */
    private String message;

    /** 业务数据 */
    private T data;

    /**
     * 成功响应，无数据。
     *
     * @param <T> 业务数据类型
     * @return 统一返回体
     */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), "success", null);
    }

    /**
     * 成功响应，携带数据。
     *
     * @param data 业务数据
     * @param <T>  业务数据类型
     * @return 统一返回体
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), "success", data);
    }

    /**
     * 失败响应，使用预定义状态码。
     *
     * @param resultCode 状态码枚举
     * @param <T>        业务数据类型
     * @return 统一返回体
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 失败响应，自定义状态码与提示信息。
     *
     * @param code    状态码
     * @param message 提示信息
     * @param <T>     业务数据类型
     * @return 统一返回体
     */
    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
