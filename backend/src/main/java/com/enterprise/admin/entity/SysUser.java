package com.enterprise.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统用户实体，对应表 sys_user。
 */
@Getter
@Setter
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /** 登录账号 */
    private String username;

    /** BCrypt 密码密文 */
    private String password;

    /** 用户姓名 */
    private String nickname;

    /** 手机号 */
    private String mobile;

    /** 邮箱 */
    private String email;

    /** 所属部门ID */
    private Long deptId;

    /** 状态：1-启用，0-停用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    /** 最后登录IP */
    private String lastLoginIp;

    /** Token版本号，递增可使该用户全部会话失效 */
    private Integer tokenVersion;
}
