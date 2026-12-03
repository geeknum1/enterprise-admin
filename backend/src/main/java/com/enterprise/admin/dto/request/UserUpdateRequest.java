package com.enterprise.admin.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 修改用户请求。
 */
@Data
@Schema(description = "修改用户请求")
public class UserUpdateRequest {

    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "2")
    private Long id;

    /** 姓名 */
    @NotBlank(message = "姓名不能为空")
    @Size(min = 2, max = 20, message = "姓名长度需为2~20个字符")
    @Schema(description = "姓名", example = "张三")
    private String nickname;

    /** 手机号 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号", example = "13800000001")
    private String mobile;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    /** 所属部门ID */
    @NotNull(message = "所属部门不能为空")
    @Schema(description = "所属部门ID", example = "1")
    private Long deptId;

    /** 角色ID列表 */
    @NotEmpty(message = "至少选择1个角色")
    @Schema(description = "角色ID列表", example = "[2]")
    private List<Long> roleIds;

    /** 备注 */
    @Size(max = 200, message = "备注长度不能超过200个字符")
    @Schema(description = "备注")
    private String remark;
}
