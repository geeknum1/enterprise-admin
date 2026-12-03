package com.enterprise.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 登录日志实体，对应表 sys_login_log。
 */
@Getter
@Setter
@TableName("sys_login_log")
public class SysLoginLog extends BaseEntity {

    /** 登录用户名 */
    private String username;

    /** 登录IP */
    private String ip;

    /** 登录地点 */
    private String location;

    /** 浏览器 */
    private String browser;

    /** 操作系统 */
    private String os;

    /** 登录状态：1-成功，0-失败 */
    private Integer status;

    /** 结果描述 */
    private String message;

    /** 登录时间 */
    private LocalDateTime loginTime;
}
