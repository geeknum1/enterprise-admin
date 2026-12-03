package com.enterprise.admin.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 首页统计指标。
 */
@Data
@Schema(description = "首页统计指标")
public class DashboardStatsVO {

    /** 用户总数 */
    @Schema(description = "用户总数")
    private Long userTotal;

    /** 启用用户数 */
    @Schema(description = "启用用户数")
    private Long enabledUsers;

    /** 角色数 */
    @Schema(description = "角色数")
    private Long roleTotal;

    /** 今日登录成功次数 */
    @Schema(description = "今日登录成功次数")
    private Long todayLoginCount;

    /** 今日登录失败次数 */
    @Schema(description = "今日登录失败次数")
    private Long todayLoginFailCount;
}
