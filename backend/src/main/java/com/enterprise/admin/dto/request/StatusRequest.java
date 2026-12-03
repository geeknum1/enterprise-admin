package com.enterprise.admin.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 状态变更请求。
 */
@Data
@Schema(description = "状态变更请求")
public class StatusRequest {

    /** 状态：1-启用，0-停用 */
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态值只能为0或1")
    @Max(value = 1, message = "状态值只能为0或1")
    @Schema(description = "状态：1-启用，0-停用", example = "1")
    private Integer status;
}
