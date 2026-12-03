package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息响应。
 */
@Data
@Schema(description = "用户信息")
public class UserVO {

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long id;

    /** 用户名 */
    @Schema(description = "用户名")
    private String username;

    /** 姓名 */
    @Schema(description = "姓名")
    private String nickname;

    /** 手机号 */
    @Schema(description = "手机号")
    private String mobile;

    /** 邮箱 */
    @Schema(description = "邮箱")
    private String email;

    /** 部门ID */
    @Schema(description = "部门ID")
    private Long deptId;

    /** 部门名称 */
    @Schema(description = "部门名称")
    private String deptName;

    /** 角色列表 */
    @Schema(description = "角色列表")
    private List<RoleInfo> roles;

    /** 角色ID列表，仅详情返回 */
    @Schema(description = "角色ID列表")
    private List<Long> roleIds;

    /** 状态：1-启用，0-停用 */
    @Schema(description = "状态")
    private Integer status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    /** 最后登录时间 */
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 角色简要信息。
     */
    @Data
    @Schema(description = "角色简要信息")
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
