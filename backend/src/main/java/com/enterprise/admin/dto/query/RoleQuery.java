package com.enterprise.admin.dto.query;

import lombok.Data;

/**
 * 角色分页查询条件。
 */
@Data
public class RoleQuery extends PageQuery {

    /** 角色名称，模糊匹配 */
    private String roleName;

    /** 角色编码，模糊匹配 */
    private String roleCode;

    /** 状态：1-启用，0-停用 */
    private Integer status;
}
