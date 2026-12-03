package com.enterprise.admin.controller;

import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.response.DashboardStatsVO;
import com.enterprise.admin.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页接口。
 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "首页")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 查询首页统计指标。
     *
     * @return 统计指标
     */
    @GetMapping("/stats")
    @PreAuthorize("@perm.has('dashboard:view')")
    @Operation(summary = "首页统计指标")
    public Result<DashboardStatsVO> stats() {
        return Result.success(dashboardService.stats());
    }
}
