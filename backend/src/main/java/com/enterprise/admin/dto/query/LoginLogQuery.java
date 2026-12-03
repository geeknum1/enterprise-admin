package com.enterprise.admin.dto.query;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 登录日志查询条件。
 */
@Data
public class LoginLogQuery extends PageQuery {

    /** 用户名，模糊匹配 */
    private String username;

    /** 登录IP，模糊匹配 */
    private String ip;

    /** 状态：1-成功，0-失败 */
    private Integer status;

    /** 登录时间起 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    /** 登录时间止 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
