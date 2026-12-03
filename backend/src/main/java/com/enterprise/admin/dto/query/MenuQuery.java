package com.enterprise.admin.dto.query;

import lombok.Data;

/**
 * 菜单查询条件。
 */
@Data
public class MenuQuery {

    /** 菜单名称，模糊匹配 */
    private String menuName;

    /** 状态：1-启用，0-停用 */
    private Integer status;
}
