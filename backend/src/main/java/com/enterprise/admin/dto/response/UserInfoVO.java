package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 当前登录用户信息响应，用于前端渲染用户信息、按钮权限和动态菜单。
 */
@Data
@Schema(description = "当前登录用户信息")
public class UserInfoVO {

    /** 用户基础信息 */
    @Schema(description = "用户基础信息")
    private UserProfile user;

    /** 角色列表 */
    @Schema(description = "角色列表")
    private List<RoleInfo> roles;

    /** 权限标识列表，超级管理员返回 *:*:* */
    @Schema(description = "权限标识列表")
    private List<String> permissions;

    /** 菜单树，仅包含目录与菜单 */
    @Schema(description = "菜单树")
    private List<MenuVO> menus;

    /**
     * 用户基础信息。
     */
    @Data
    @Schema(description = "用户基础信息")
    public static class UserProfile {

        /** 用户ID */
        @Schema(description = "用户ID")
        private Long id;

        /** 用户名 */
        @Schema(description = "用户名")
        private String username;

        /** 姓名 */
        @Schema(description = "姓名")
        private String nickname;

        /** 部门ID */
        @Schema(description = "部门ID")
        private Long deptId;

        /** 部门名称 */
        @Schema(description = "部门名称")
        private String deptName;

        /** 手机号 */
        @Schema(description = "手机号")
        private String mobile;

        /** 邮箱 */
        @Schema(description = "邮箱")
        private String email;
    }

    /**
     * 角色信息。
     */
    @Data
    @Schema(description = "角色信息")
    public static class RoleInfo {

        /** 角色ID */
        @Schema(description = "角色ID")
        private Long id;

        /** 角色名称 */
        @Schema(description = "角色名称")
        private String roleName;

        /** 角色编码 */
        @Schema(description = "角色编码")
        private String roleCode;
    }
}
