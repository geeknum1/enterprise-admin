package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 部门下拉选项。
 */
@Data
@Schema(description = "部门下拉选项")
public class DeptOptionVO {

    /** 部门ID */
    @Schema(description = "部门ID")
    private Long id;

    /** 部门名称 */
    @Schema(description = "部门名称")
    private String deptName;
}
