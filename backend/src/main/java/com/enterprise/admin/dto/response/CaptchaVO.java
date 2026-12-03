package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图形验证码响应。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "图形验证码")
public class CaptchaVO {

    /** 验证码标识 */
    @Schema(description = "验证码标识，登录时回传")
    private String captchaKey;

    /** 验证码图片 Base64 */
    @Schema(description = "验证码图片，data:image/png;base64 格式")
    private String captchaImage;

    /** 有效期（秒） */
    @Schema(description = "有效期（秒）")
    private Long expireSeconds;
}
