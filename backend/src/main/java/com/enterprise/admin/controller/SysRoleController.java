package com.enterprise.admin.controller;

import com.enterprise.admin.common.annotation.OperationLog;
import com.enterprise.admin.common.enums.OperationTypeEnum;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.query.RoleQuery;
import com.enterprise.admin.dto.request.RoleCreateRequest;
import com.enterprise.admin.dto.request.RoleMenuRequest;
import com.enterprise.admin.dto.request.RoleUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.MenuVO;
import com.enterprise.admin.dto.response.RoleVO;
import com.enterprise.admin.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色管理接口。
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(name = "角色管理")
public class SysRoleController {

    private final RoleService roleService;

    /**
     * 分页条件查询角色。
     *
     * @param query 查询条件
     * @return 角色分页数据
     */
    @GetMapping("/page")
    @PreAuthorize("@perm.has('system:role:list')")
    @Operation(summary = "分页查询角色")
    public Result<PageResult<RoleVO>> page(RoleQuery query) {
        return Result.success(roleService.page(query));
    }

    /**
     * 查询角色详情。
     *
     * @param id 角色ID
     * @return 角色详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("@perm.has('system:role:list')")
    @Operation(summary = "查询角色详情")
    public Result<RoleVO> detail(@PathVariable("id") Long id) {
        return Result.success(roleService.detail(id));
    }

    /**
     * 新增角色。
     *
     * @param request 新增请求
     * @return 新角色ID
     */
    @PostMapping
    @PreAuthorize("@perm.has('system:role:create')")
    @OperationLog(module = "角色管理", type = OperationTypeEnum.CREATE)
    @Operation(summary = "新增角色")
    public Result<Long> create(@Valid @RequestBody RoleCreateRequest request) {
        return Result.success(roleService.create(request));
    }

    /**
     * 修改角色。
     *
     * @param request 修改请求
     * @return 空响应
     */
    @PutMapping
    @PreAuthorize("@perm.has('system:role:update')")
    @OperationLog(module = "角色管理", type = OperationTypeEnum.UPDATE)
    @Operation(summary = "修改角色")
    public Result<Void> update(@Valid @RequestBody RoleUpdateRequest request) {
        roleService.update(request);
        return Result.success();
    }

    /**
     * 删除角色（逻辑删除）。
     *
     * @param id 角色ID
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.has('system:role:delete')")
    @OperationLog(module = "角色管理", type = OperationTypeEnum.DELETE)
    @Operation(summary = "删除角色")
    public Result<Void> delete(@PathVariable("id") Long id) {
        roleService.delete(id);
        return Result.success();
    }

    /**
     * 启用或停用角色。
     *
     * @param id      角色ID
     * @param request 状态请求
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("@perm.has('system:role:status')")
    @OperationLog(module = "角色管理", type = OperationTypeEnum.STATUS)
    @Operation(summary = "启用或停用角色")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request) {
        roleService.updateStatus(id, request);
        return Result.success();
    }

    /**
     * 查询角色已授权的菜单ID列表。
     *
     * @param id 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/{id}/menu-ids")
    @PreAuthorize("@perm.has('system:role:assign')")
    @Operation(summary = "查询角色已授权菜单")
    public Result<List<Long>> menuIds(@PathVariable("id") Long id) {
        return Result.success(roleService.menuIds(id));
    }

    /**
     * 保存角色菜单授权。
     *
     * @param id      角色ID
     * @param request 授权请求
     * @return 空响应
     */
    @PutMapping("/{id}/menus")
    @PreAuthorize("@perm.has('system:role:assign')")
    @OperationLog(module = "角色管理", type = OperationTypeEnum.ASSIGN)
    @Operation(summary = "保存角色菜单授权")
    public Result<Void> assignMenus(@PathVariable("id") Long id, @RequestBody RoleMenuRequest request) {
        roleService.assignMenus(id, request);
        return Result.success();
    }

    /**
     * 查询全部启用菜单树，用于授权选择。
     *
     * @return 菜单树
     */
    @GetMapping("/menus/tree")
    @PreAuthorize("@perm.has('system:role:assign')")
    @Operation(summary = "查询菜单授权树")
    public Result<List<MenuVO>> menuTree() {
        return Result.success(roleService.menuTree());
    }
}
