package com.enterprise.admin.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一状态码枚举。
 *
 * <p>code 为 1000~1999 时属于业务错误，HTTP 状态码保持 200。</p>
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无操作权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    CONFLICT(409, "数据冲突"),
    BUSINESS_ERROR(1000, "业务处理失败"),
    LOGIN_FAILED(1001, "用户名或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已停用"),
    LOGIN_LOCKED(1003, "尝试次数过多，请 10 分钟后再试"),
    OLD_PASSWORD_ERROR(1004, "旧密码错误"),
    RELATED_DATA_EXISTS(1005, "存在关联数据，无法操作"),
    SYSTEM_ERROR(500, "系统繁忙，请稍后重试");

    /** 状态码 */
    private final Integer code;

    /** 提示信息 */
    private final String message;
}
