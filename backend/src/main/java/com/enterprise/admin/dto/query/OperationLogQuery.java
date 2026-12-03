package com.enterprise.admin.dto.query;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 操作日志查询条件。
 */
@Data
public class OperationLogQuery extends PageQuery {

    /** 操作模块，模糊匹配 */
    private String module;

    /** 操作类型 */
    private String operationType;

    /** 操作人，模糊匹配 */
    private String operatorName;

    /** 状态：1-成功，0-失败 */
    private Integer status;

    /** 操作时间起 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    /** 操作时间止 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
