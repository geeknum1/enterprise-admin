package com.enterprise.admin.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改菜单请求。
 */
@Data
@Schema(description = "修改菜单请求")
public class MenuUpdateRequest {

    /** 菜单ID */
    @NotNull(message = "菜单ID不能为空")
    @Schema(description = "菜单ID", example = "101")
    private Long id;

    /** 上级菜单ID，顶级为0 */
    @Schema(description = "上级菜单ID，顶级为0", example = "100")
    private Long parentId;

    /** 菜单名称 */
    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称长度不能超过50个字符")
    @Schema(description = "菜单名称", example = "用户管理")
    private String menuName;

    /** 菜单类型：M-目录，C-菜单，B-按钮 */
    @NotBlank(message = "菜单类型不能为空")
    @Pattern(regexp = "^[MCB]$", message = "菜单类型只能为 M、C 或 B")
    @Schema(description = "菜单类型：M-目录，C-菜单，B-按钮", example = "C")
    private String menuType;

    /** 路由路径 */
    @Size(max = 200, message = "路由路径长度不能超过200个字符")
    @Schema(description = "路由路径", example = "/system/user")
    private String path;

    /** 前端组件路径 */
    @Size(max = 200, message = "组件路径长度不能超过200个字符")
    @Schema(description = "前端组件路径", example = "system/user/index")
    private String component;

    /** 权限标识 */
    @Size(max = 100, message = "权限标识长度不能超过100个字符")
    @Schema(description = "权限标识", example = "system:user:list")
    private String permissionCode;

    /** 菜单图标 */
    @Size(max = 50, message = "图标长度不能超过50个字符")
    @Schema(description = "菜单图标", example = "User")
    private String icon;

    /** 排序值 */
    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序值不能小于0")
    @Schema(description = "排序值", example = "1")
    private Integer sort;

    /** 是否显示：1-显示，0-隐藏 */
    @NotNull(message = "是否显示不能为空")
    @Min(value = 0, message = "是否显示只能为0或1")
    @Max(value = 1, message = "是否显示只能为0或1")
    @Schema(description = "是否显示：1-显示，0-隐藏", example = "1")
    private Integer visible;

    /** 状态：1-启用，0-停用 */
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态值只能为0或1")
    @Max(value = 1, message = "状态值只能为0或1")
    @Schema(description = "状态：1-启用，0-停用", example = "1")
    private Integer status;
}
