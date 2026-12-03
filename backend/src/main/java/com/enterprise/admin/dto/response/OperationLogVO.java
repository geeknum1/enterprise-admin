package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志响应。
 */
@Data
@Schema(description = "操作日志")
public class OperationLogVO {

    /** 日志ID */
    @Schema(description = "日志ID")
    private Long id;

    /** 操作模块 */
    @Schema(description = "操作模块")
    private String module;

    /** 操作类型 */
    @Schema(description = "操作类型")
    private String operationType;

    /** 操作人ID */
    @Schema(description = "操作人ID")
    private Long operatorId;

    /** 操作人姓名 */
    @Schema(description = "操作人姓名")
    private String operatorName;

    /** 操作人所属部门 */
    @Schema(description = "操作人所属部门")
    private String deptName;

    /** 请求方式 */
    @Schema(description = "请求方式")
    private String requestMethod;

    /** 请求地址 */
    @Schema(description = "请求地址")
    private String requestUrl;

    /** 请求参数（敏感字段已脱敏） */
    @Schema(description = "请求参数")
    private String requestParam;

    /** 响应摘要 */
    @Schema(description = "响应摘要")
    private String responseSummary;

    /** 操作IP */
    @Schema(description = "操作IP")
    private String ip;

    /** 浏览器 User-Agent */
    @Schema(description = "浏览器 User-Agent")
    private String userAgent;

    /** 状态：1-成功，0-失败 */
    @Schema(description = "状态")
    private Integer status;

    /** 异常信息 */
    @Schema(description = "异常信息")
    private String errorMsg;

    /** 耗时（毫秒） */
    @Schema(description = "耗时（毫秒）")
    private Integer costMs;

    /** 操作时间 */
    @Schema(description = "操作时间")
    private LocalDateTime createTime;
}
