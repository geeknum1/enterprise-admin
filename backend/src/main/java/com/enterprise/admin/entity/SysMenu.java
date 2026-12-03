package com.enterprise.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统菜单实体，对应表 sys_menu。
 */
@Getter
@Setter
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    /** 上级菜单ID，顶级为0 */
    private Long parentId;

    /** 菜单名称 */
    private String menuName;

    /** 菜单类型：M-目录，C-菜单，B-按钮 */
    private String menuType;

    /** 路由路径 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 权限标识 */
    private String permissionCode;

    /** 菜单图标 */
    private String icon;

    /** 排序值 */
    private Integer sort;

    /** 是否显示：1-显示，0-隐藏 */
    private Integer visible;

    /** 状态：1-启用，0-停用 */
    private Integer status;
}
