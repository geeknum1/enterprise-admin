package com.enterprise.admin.controller;

import com.enterprise.admin.common.annotation.OperationLog;
import com.enterprise.admin.common.enums.OperationTypeEnum;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.query.OperationLogQuery;
import com.enterprise.admin.dto.response.OperationLogVO;
import com.enterprise.admin.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 操作日志接口。
 */
@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
@Tag(name = "操作日志")
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页查询操作日志。
     *
     * @param query 查询条件
     * @return 操作日志分页数据
     */
    @GetMapping("/operations")
    @PreAuthorize("@perm.has('monitor:operation-log:list')")
    @Operation(summary = "分页查询操作日志")
    public Result<PageResult<OperationLogVO>> page(OperationLogQuery query) {
        return Result.success(operationLogService.page(query));
    }

    /**
     * 查询操作日志详情。
     *
     * @param id 日志ID
     * @return 日志详情
     */
    @GetMapping("/operations/{id}")
    @PreAuthorize("@perm.has('monitor:operation-log:list')")
    @Operation(summary = "查询操作日志详情")
    public Result<OperationLogVO> detail(@PathVariable("id") Long id) {
        return Result.success(operationLogService.detail(id));
    }

    /**
     * 按日期清理操作日志，仅超级管理员可操作。
     *
     * @param beforeDate 清理该日期之前的日志
     * @return 空响应
     */
    @DeleteMapping("/operations")
    @PreAuthorize("@perm.has('monitor:operation-log:clean')")
    @OperationLog(module = "操作日志", type = OperationTypeEnum.CLEAN)
    @Operation(summary = "按日期清理操作日志")
    public Result<Void> clean(
            @RequestParam("beforeDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beforeDate) {
        operationLogService.clean(beforeDate);
        return Result.success();
    }
}
