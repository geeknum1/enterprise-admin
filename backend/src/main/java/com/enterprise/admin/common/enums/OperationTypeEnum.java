package com.enterprise.admin.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作类型枚举，对应操作日志的 operation_type。
 */
@Getter
@AllArgsConstructor
public enum OperationTypeEnum {

    /** 新增 */
    CREATE("新增"),

    /** 编辑 */
    UPDATE("编辑"),

    /** 删除 */
    DELETE("删除"),

    /** 启用/停用 */
    STATUS("启停"),

    /** 分配权限 */
    ASSIGN("授权"),

    /** 重置密码 */
    RESET_PASSWORD("重置密码"),

    /** 清理日志 */
    CLEAN("清理");

    /** 操作类型名称 */
    private final String label;
}
