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
 * 修改部门请求。
 */
@Data
@Schema(description = "修改部门请求")
public class DeptUpdateRequest {

    /** 部门ID */
    @NotNull(message = "部门ID不能为空")
    @Schema(description = "部门ID", example = "2")
    private Long id;

    /** 上级部门ID，顶级为0 */
    @Schema(description = "上级部门ID，顶级为0", example = "1")
    private Long parentId;

    /** 部门名称 */
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 50, message = "部门名称长度不能超过50个字符")
    @Schema(description = "部门名称", example = "研发部")
    private String deptName;

    /** 负责人 */
    @Size(max = 20, message = "负责人长度不能超过20个字符")
    @Schema(description = "负责人", example = "张三")
    private String leader;

    /** 联系电话 */
    @Pattern(regexp = "^$|^[0-9-]{6,20}$", message = "联系电话格式不正确")
    @Schema(description = "联系电话", example = "13800000001")
    private String phone;

    /** 排序值 */
    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序值不能小于0")
    @Schema(description = "排序值", example = "1")
    private Integer sort;

    /** 状态：1-启用，0-停用 */
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态值只能为0或1")
    @Max(value = 1, message = "状态值只能为0或1")
    @Schema(description = "状态：1-启用，0-停用", example = "1")
    private Integer status;
}
