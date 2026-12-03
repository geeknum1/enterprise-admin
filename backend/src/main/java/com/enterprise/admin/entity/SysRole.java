package com.enterprise.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统角色实体，对应表 sys_role。
 */
@Getter
@Setter
@TableName("sys_role")
public class SysRole extends BaseEntity {

    /** 角色名称 */
    private String roleName;

    /** 角色编码 */
    private String roleCode;

    /** 排序值 */
    private Integer sort;

    /** 状态：1-启用，0-停用 */
    private Integer status;

    /** 是否内置：1-内置，0-普通 */
    private Integer builtIn;

    /** 备注 */
    private String remark;
}
