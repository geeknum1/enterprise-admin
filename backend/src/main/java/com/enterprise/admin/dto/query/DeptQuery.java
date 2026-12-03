package com.enterprise.admin.dto.query;

import lombok.Data;

/**
 * 部门查询条件。
 */
@Data
public class DeptQuery {

    /** 部门名称，模糊匹配 */
    private String deptName;

    /** 状态：1-启用，0-停用 */
    private Integer status;
}
