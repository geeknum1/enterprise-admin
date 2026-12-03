package com.enterprise.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统部门实体，对应表 sys_dept。
 */
@Getter
@Setter
@TableName("sys_dept")
public class SysDept extends BaseEntity {

    /** 上级部门ID，顶级为0 */
    private Long parentId;

    /** 部门名称 */
    private String deptName;

    /** 祖级路径 */
    private String ancestors;

    /** 负责人 */
    private String leader;

    /** 联系电话 */
    private String phone;

    /** 排序值 */
    private Integer sort;

    /** 状态：1-启用，0-停用 */
    private Integer status;
}
