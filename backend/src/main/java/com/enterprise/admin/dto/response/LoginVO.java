package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 登录响应。
 */
@Data
@Schema(description = "登录响应")
public class LoginVO {

    /** JWT token */
    @Schema(description = "JWT token")
    private String token;

    /** 有效期（秒） */
    @Schema(description = "有效期（秒）", example = "86400")
    private Long expiresIn;

    /** 用户基础信息 */
    @Schema(description = "用户基础信息")
    private User user;

    /**
     * 登录用户基础信息。
     */
    @Data
    @Schema(description = "登录用户基础信息")
    public static class User {

        /** 用户ID */
        @Schema(description = "用户ID")
        private Long id;

        /** 用户名 */
        @Schema(description = "用户名")
        private String username;

        /** 姓名 */
        @Schema(description = "姓名")
        private String nickname;

        /** 部门名称 */
        @Schema(description = "部门名称")
        private String deptName;

        /** 角色编码列表 */
        @Schema(description = "角色编码列表")
        private List<String> roles;
    }
}
