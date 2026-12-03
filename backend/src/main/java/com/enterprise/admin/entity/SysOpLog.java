package com.enterprise.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 操作日志实体，对应表 sys_op_log。
 */
@Getter
@Setter
@TableName("sys_op_log")
public class SysOpLog extends BaseEntity {

    /** 操作模块 */
    private String module;

    /** 操作类型 */
    private String operationType;

    /** 操作人ID */
    private Long operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 操作人所属部门 */
    private String deptName;

    /** 请求方式 */
    private String requestMethod;

    /** 请求地址 */
    private String requestUrl;

    /** 请求参数（敏感字段已脱敏） */
    private String requestParam;

    /** 响应摘要 */
    private String responseSummary;

    /** 操作IP */
    private String ip;

    /** 浏览器 User-Agent */
    private String userAgent;

    /** 操作状态：1-成功，0-失败 */
    private Integer status;

    /** 异常信息 */
    private String errorMsg;

    /** 耗时（毫秒） */
    private Integer costMs;
}
