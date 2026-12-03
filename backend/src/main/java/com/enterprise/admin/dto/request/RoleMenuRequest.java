package com.enterprise.admin.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 角色菜单授权请求。
 */
@Data
@Schema(description = "角色菜单授权请求")
public class RoleMenuRequest {

    /** 菜单ID列表 */
    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}
