package com.enterprise.admin.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求。
 */
@Data
@Schema(description = "登录请求")
public class LoginRequest {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名", example = "admin")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 20, message = "密码长度需为8~20位")
    @Schema(description = "密码", example = "admin123")
    private String password;

    /** 验证码标识 */
    @Size(max = 64, message = "验证码标识不合法")
    @Schema(description = "验证码标识，从 /auth/captcha 获取")
    private String captchaKey;

    /** 验证码 */
    @Size(max = 10, message = "验证码不合法")
    @Schema(description = "图形验证码")
    private String captchaCode;
}
