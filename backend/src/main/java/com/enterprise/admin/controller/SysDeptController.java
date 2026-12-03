package com.enterprise.admin.controller;

import com.enterprise.admin.common.annotation.OperationLog;
import com.enterprise.admin.common.enums.OperationTypeEnum;
import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.query.DeptQuery;
import com.enterprise.admin.dto.request.DeptCreateRequest;
import com.enterprise.admin.dto.request.DeptUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.DeptVO;
import com.enterprise.admin.service.DeptService;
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
 * 部门管理接口。
 */
@RestController
@RequestMapping("/dept")
@RequiredArgsConstructor
@Tag(name = "部门管理")
public class SysDeptController {

    private final DeptService deptService;

    /**
     * 查询部门树。
     *
     * @param query 查询条件
     * @return 部门树
     */
    @GetMapping("/tree")
    @PreAuthorize("@perm.has('system:dept:list')")
    @Operation(summary = "查询部门树")
    public Result<List<DeptVO>> tree(DeptQuery query) {
        return Result.success(deptService.tree(query));
    }

    /**
     * 新增部门。
     *
     * @param request 新增请求
     * @return 新部门ID
     */
    @PostMapping
    @PreAuthorize("@perm.has('system:dept:create')")
    @OperationLog(module = "部门管理", type = OperationTypeEnum.CREATE)
    @Operation(summary = "新增部门")
    public Result<Long> create(@Valid @RequestBody DeptCreateRequest request) {
        return Result.success(deptService.create(request));
    }

    /**
     * 修改部门。
     *
     * @param request 修改请求
     * @return 空响应
     */
    @PutMapping
    @PreAuthorize("@perm.has('system:dept:update')")
    @OperationLog(module = "部门管理", type = OperationTypeEnum.UPDATE)
    @Operation(summary = "修改部门")
    public Result<Void> update(@Valid @RequestBody DeptUpdateRequest request) {
        deptService.update(request);
        return Result.success();
    }

    /**
     * 删除部门（逻辑删除）。
     *
     * @param id 部门ID
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.has('system:dept:delete')")
    @OperationLog(module = "部门管理", type = OperationTypeEnum.DELETE)
    @Operation(summary = "删除部门")
    public Result<Void> delete(@PathVariable("id") Long id) {
        deptService.delete(id);
        return Result.success();
    }

    /**
     * 启用或停用部门。
     *
     * @param id      部门ID
     * @param request 状态请求
     * @return 空响应
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("@perm.has('system:dept:status')")
    @OperationLog(module = "部门管理", type = OperationTypeEnum.STATUS)
    @Operation(summary = "启用或停用部门")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request) {
        deptService.updateStatus(id, request);
        return Result.success();
    }
}
