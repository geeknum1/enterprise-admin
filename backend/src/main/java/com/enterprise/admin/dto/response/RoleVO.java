package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色信息响应。
 */
@Data
@Schema(description = "角色信息")
public class RoleVO {

    /** 角色ID */
    @Schema(description = "角色ID")
    private Long id;

    /** 角色名称 */
    @Schema(description = "角色名称")
    private String roleName;

    /** 角色编码 */
    @Schema(description = "角色编码")
    private String roleCode;

    /** 排序值 */
    @Schema(description = "排序值")
    private Integer sort;

    /** 状态：1-启用，0-停用 */
    @Schema(description = "状态")
    private Integer status;

    /** 是否内置：1-内置，0-普通 */
    @Schema(description = "是否内置")
    private Integer builtIn;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
