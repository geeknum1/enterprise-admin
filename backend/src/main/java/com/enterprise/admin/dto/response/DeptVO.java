package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门信息响应。
 */
@Data
@Schema(description = "部门信息")
public class DeptVO {

    /** 部门ID */
    @Schema(description = "部门ID")
    private Long id;

    /** 上级部门ID */
    @Schema(description = "上级部门ID")
    private Long parentId;

    /** 部门名称 */
    @Schema(description = "部门名称")
    private String deptName;

    /** 祖级路径 */
    @Schema(description = "祖级路径")
    private String ancestors;

    /** 负责人 */
    @Schema(description = "负责人")
    private String leader;

    /** 联系电话 */
    @Schema(description = "联系电话")
    private String phone;

    /** 排序值 */
    @Schema(description = "排序值")
    private Integer sort;

    /** 状态：1-启用，0-停用 */
    @Schema(description = "状态")
    private Integer status;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 子部门 */
    @Schema(description = "子部门")
    private List<DeptVO> children = new ArrayList<>();
}
