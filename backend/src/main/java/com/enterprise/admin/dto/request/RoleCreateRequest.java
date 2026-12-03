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
 * 新增角色请求。
 */
@Data
@Schema(description = "新增角色请求")
public class RoleCreateRequest {

    /** 角色名称 */
    @NotBlank(message = "角色名称不能为空")
    @Size(min = 2, max = 20, message = "角色名称长度需为2~20个字符")
    @Schema(description = "角色名称", example = "人事专员")
    private String roleName;

    /** 角色编码 */
    @NotBlank(message = "角色编码不能为空")
    @Pattern(regexp = "^[A-Z0-9_]{2,50}$", message = "角色编码需为2~50位大写字母、数字或下划线")
    @Schema(description = "角色编码", example = "HR_STAFF")
    private String roleCode;

    /** 排序值 */
    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序值不能小于0")
    @Schema(description = "排序值", example = "10")
    private Integer sort;

    /** 状态：1-启用，0-停用 */
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态值只能为0或1")
    @Max(value = 1, message = "状态值只能为0或1")
    @Schema(description = "状态：1-启用，0-停用", example = "1")
    private Integer status;

    /** 备注 */
    @Size(max = 200, message = "备注长度不能超过200个字符")
    @Schema(description = "备注")
    private String remark;
}
