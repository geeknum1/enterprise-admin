package com.enterprise.admin.service;

import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.dto.query.OperationLogQuery;
import com.enterprise.admin.dto.response.OperationLogVO;
import com.enterprise.admin.entity.SysOpLog;

import java.time.LocalDate;

/**
 * 操作日志服务。
 */
public interface OperationLogService {

    /**
     * 异步保存操作日志，日志失败不影响主流程。
     *
     * @param opLog 操作日志
     */
    void saveAsync(SysOpLog opLog);

    /**
     * 分页查询操作日志。
     *
     * @param query 查询条件
     * @return 操作日志分页数据
     */
    PageResult<OperationLogVO> page(OperationLogQuery query);

    /**
     * 查询操作日志详情。
     *
     * @param id 日志ID
     * @return 日志详情
     */
    OperationLogVO detail(Long id);

    /**
     * 清理指定日期之前的操作日志。
     *
     * @param beforeDate 日期
     */
    void clean(LocalDate beforeDate);
}
