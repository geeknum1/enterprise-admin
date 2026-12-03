package com.enterprise.admin.task;

import com.enterprise.admin.entity.SysOpLog;
import com.enterprise.admin.service.LoginLogService;
import com.enterprise.admin.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日志保留任务，每日清理 90 天前的操作日志与登录日志。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogCleanupTask {

    /** 日志保留天数 */
    private static final int RETENTION_DAYS = 90;

    private final OperationLogService operationLogService;

    private final LoginLogService loginLogService;

    /**
     * 每日凌晨 2:30 清理过期日志，并记录一条系统操作日志。
     */
    @Scheduled(cron = "0 30 2 * * ?")
    public void cleanExpiredLogs() {
        LocalDate beforeDate = LocalDate.now().minusDays(RETENTION_DAYS);
        try {
            operationLogService.clean(beforeDate);
            loginLogService.cleanBefore(beforeDate);
            SysOpLog opLog = new SysOpLog();
            opLog.setModule("日志管理");
            opLog.setOperationType("清理");
            opLog.setOperatorName("系统");
            opLog.setStatus(1);
            opLog.setResponseSummary("自动清理90天前的操作日志与登录日志");
            opLog.setCostMs(0);
            opLog.setCreateTime(LocalDateTime.now());
            operationLogService.saveAsync(opLog);
            log.info("日志清理完成，清理日期：{}", beforeDate);
        } catch (Exception e) {
            log.warn("日志清理失败：{}", e.getMessage());
        }
    }
}
