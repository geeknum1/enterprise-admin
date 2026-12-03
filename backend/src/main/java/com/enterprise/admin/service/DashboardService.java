package com.enterprise.admin.service;

import com.enterprise.admin.dto.response.DashboardStatsVO;

/**
 * 首页统计服务。
 */
public interface DashboardService {

    /**
     * 查询首页统计指标。
     *
     * @return 统计指标
     */
    DashboardStatsVO stats();
}
