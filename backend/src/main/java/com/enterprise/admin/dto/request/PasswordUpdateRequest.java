package com.enterprise.admin.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 修改本人密码请求。
 */
@Data
@Schema(description = "修改本人密码请求")
public class PasswordUpdateRequest {

    /** 旧密码 */
    @NotBlank(message = "旧密码不能为空")
    @Schema(description = "旧密码")
    private String oldPassword;

    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,20}$", message = "密码需为8~20位且同时包含字母和数字")
    @Schema(description = "新密码")
    private String newPassword;
}
