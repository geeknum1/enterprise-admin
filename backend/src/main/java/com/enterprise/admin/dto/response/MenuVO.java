package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点。
 */
@Data
@Schema(description = "菜单树节点")
public class MenuVO {

    /** 菜单ID */
    @Schema(description = "菜单ID")
    private Long id;

    /** 上级菜单ID */
    @Schema(description = "上级菜单ID")
    private Long parentId;

    /** 菜单名称 */
    @Schema(description = "菜单名称")
    private String menuName;

    /** 菜单类型：M-目录，C-菜单 */
    @Schema(description = "菜单类型：M-目录，C-菜单")
    private String menuType;

    /** 路由路径 */
    @Schema(description = "路由路径")
    private String path;

    /** 前端组件路径 */
    @Schema(description = "前端组件路径")
    private String component;

    /** 权限标识 */
    @Schema(description = "权限标识")
    private String permissionCode;

    /** 菜单图标 */
    @Schema(description = "菜单图标")
    private String icon;

    /** 排序值 */
    @Schema(description = "排序值")
    private Integer sort;

    /** 是否显示：1-显示，0-隐藏 */
    @Schema(description = "是否显示")
    private Integer visible;

    /** 状态：1-启用，0-停用 */
    @Schema(description = "状态")
    private Integer status;

    /** 子菜单 */
    @Schema(description = "子菜单")
    private List<MenuVO> children = new ArrayList<>();
}
