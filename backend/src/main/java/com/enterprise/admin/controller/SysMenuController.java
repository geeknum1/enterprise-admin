package com.enterprise.admin.controller;

import com.enterprise.admin.common.annotation.OperationLog;
import com.enterprise.admin.common.enums.OperationTypeEnum;
import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.query.MenuQuery;
import com.enterprise.admin.dto.request.MenuCreateRequest;
import com.enterprise.admin.dto.request.MenuUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.MenuVO;
import com.enterprise.admin.service.MenuService;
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
 * 菜单管理接口。
 */
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
@Tag(name = "菜单管理")
public class SysMenuController {

    private final MenuService menuService;

    /**
     * 查询菜单树。
     *
     * @param query 查询条件
     * @return 菜单树
     */
    @GetMapping("/tree")
    @PreAuthorize("@perm.has('system:menu:list')")
    @Operation(summary = "查询菜单树")
    public Result<List<MenuVO>> tree(MenuQuery query) {
        return Result.success(menuService.tree(query));
    }

    /**
     * 新增菜单。
     *
     * @param request 新增请求
     * @return 新菜单ID
     */
    @PostMapping
    @PreAuthorize("@perm.has('system:menu:create')")
    @OperationLog(module = "菜单管理", type = OperationTypeEnum.CREATE)
    @Operation(summary = "新增菜单")
    public Result<Long> create(@Valid @RequestBody MenuCreateRequest request) {
        return Result.success(menuService.create(request));
    }

    /**
     * 修改菜单。
     *
     * @param request 修改请求
     * @return 空响应
     */
    @PutMapping
    @PreAuthorize("@perm.has('system:menu:update')")
    @OperationLog(module = "菜单管理", type = OperationTypeEnum.UPDATE)
    @Operation(summary = "修改菜单")
    public Result<Void> update(@Valid @RequestBody MenuUpdateRequest request) {
        menuService.update(request);
        return Result.success();
    }

    /**
     * 删除菜单（逻辑删除）。
     *
     * @param id 菜单ID
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.has('system:menu:delete')")
    @OperationLog(module = "菜单管理", type = OperationTypeEnum.DELETE)
    @Operation(summary = "删除菜单")
    public Result<Void> delete(@PathVariable("id") Long id) {
        menuService.delete(id);
        return Result.success();
    }

    /**
     * 启用或停用菜单。
     *
     * @param id      菜单ID
     * @param request 状态请求
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("@perm.has('system:menu:update')")
    @OperationLog(module = "菜单管理", type = OperationTypeEnum.STATUS)
    @Operation(summary = "启用或停用菜单")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request) {
        menuService.updateStatus(id, request);
        return Result.success();
    }
}
