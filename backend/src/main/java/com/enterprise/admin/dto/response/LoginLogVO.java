package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录日志响应。
 */
@Data
@Schema(description = "登录日志")
public class LoginLogVO {

    /** 日志ID */
    @Schema(description = "日志ID")
    private Long id;

    /** 用户名 */
    @Schema(description = "用户名")
    private String username;

    /** 登录IP */
    @Schema(description = "登录IP")
    private String ip;

    /** 登录地点 */
    @Schema(description = "登录地点")
    private String location;

    /** 浏览器 */
    @Schema(description = "浏览器")
    private String browser;

    /** 操作系统 */
    @Schema(description = "操作系统")
    private String os;

    /** 状态：1-成功，0-失败 */
    @Schema(description = "状态")
    private Integer status;

    /** 结果描述 */
    @Schema(description = "结果描述")
    private String message;

    /** 登录时间 */
    @Schema(description = "登录时间")
    private LocalDateTime loginTime;
}
