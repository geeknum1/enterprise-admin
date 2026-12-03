package com.enterprise.admin.controller;

import com.enterprise.admin.common.annotation.OperationLog;
import com.enterprise.admin.common.enums.OperationTypeEnum;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.query.UserQuery;
import com.enterprise.admin.dto.request.PasswordResetRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.request.UserCreateRequest;
import com.enterprise.admin.dto.request.UserUpdateRequest;
import com.enterprise.admin.dto.response.DeptOptionVO;
import com.enterprise.admin.dto.response.RoleOptionVO;
import com.enterprise.admin.dto.response.UserVO;
import com.enterprise.admin.service.SysUserService;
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
 * 用户管理接口。
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class SysUserController {

    private final SysUserService userService;

    /**
     * 分页条件查询用户。
     *
     * @param query 查询条件
     * @return 用户分页数据
     */
    @GetMapping("/page")
    @PreAuthorize("@perm.has('system:user:list')")
    @Operation(summary = "分页查询用户")
    public Result<PageResult<UserVO>> page(UserQuery query) {
        return Result.success(userService.page(query));
    }

    /**
     * 查询部门下拉选项。
     *
     * @return 部门选项列表
     */
    @GetMapping("/options/depts")
    @PreAuthorize("@perm.has('system:user:list')")
    @Operation(summary = "部门下拉选项")
    public Result<List<DeptOptionVO>> deptOptions() {
        return Result.success(userService.deptOptions());
    }

    /**
     * 查询角色下拉选项。
     *
     * @return 角色选项列表
     */
    @GetMapping("/options/roles")
    @PreAuthorize("@perm.has('system:user:list')")
    @Operation(summary = "角色下拉选项")
    public Result<List<RoleOptionVO>> roleOptions() {
        return Result.success(userService.roleOptions());
    }

    /**
     * 查询用户详情。
     *
     * @param id 用户ID
     * @return 用户详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("@perm.has('system:user:list')")
    @Operation(summary = "查询用户详情")
    public Result<UserVO> detail(@PathVariable("id") Long id) {
        return Result.success(userService.detail(id));
    }

    /**
     * 新增用户。
     *
     * @param request 新增请求
     * @return 新用户ID
     */
    @PostMapping
    @PreAuthorize("@perm.has('system:user:create')")
    @OperationLog(module = "用户管理", type = OperationTypeEnum.CREATE)
    @Operation(summary = "新增用户")
    public Result<Long> create(@Valid @RequestBody UserCreateRequest request) {
        return Result.success(userService.create(request));
    }

    /**
     * 修改用户。
     *
     * @param request 修改请求
     * @return 空响应
     */
    @PutMapping
    @PreAuthorize("@perm.has('system:user:update')")
    @OperationLog(module = "用户管理", type = OperationTypeEnum.UPDATE)
    @Operation(summary = "修改用户")
    public Result<Void> update(@Valid @RequestBody UserUpdateRequest request) {
        userService.update(request);
        return Result.success();
    }

    /**
     * 删除用户（逻辑删除）。
     *
     * @param id 用户ID
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.has('system:user:delete')")
    @OperationLog(module = "用户管理", type = OperationTypeEnum.DELETE)
    @Operation(summary = "删除用户")
    public Result<Void> delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return Result.success();
    }

    /**
     * 重置用户密码。
     *
     * @param id      用户ID
     * @param request 重置密码请求
     * @return 空响应
     */
    @PutMapping("/{id}/password")
    @PreAuthorize("@perm.has('system:user:reset-password')")
    @OperationLog(module = "用户管理", type = OperationTypeEnum.RESET_PASSWORD)
    @Operation(summary = "重置用户密码")
    public Result<Void> resetPassword(@PathVariable("id") Long id, @Valid @RequestBody PasswordResetRequest request) {
        userService.resetPassword(id, request);
        return Result.success();
    }

    /**
     * 启用或停用用户。
     *
     * @param id      用户ID
     * @param request 状态请求
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("@perm.has('system:user:status')")
    @OperationLog(module = "用户管理", type = OperationTypeEnum.STATUS)
    @Operation(summary = "启用或停用用户")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request) {
        userService.updateStatus(id, request);
        return Result.success();
    }
}
