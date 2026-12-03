package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.admin.common.exception.BusinessException;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.ResultCode;
import com.enterprise.admin.dto.query.OperationLogQuery;
import com.enterprise.admin.dto.response.OperationLogVO;
import com.enterprise.admin.entity.SysOpLog;
import com.enterprise.admin.mapper.SysOpLogMapper;
import com.enterprise.admin.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

/**
 * 操作日志服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final SysOpLogMapper opLogMapper;

    @Override
    @Async("operationLogExecutor")
    public void saveAsync(SysOpLog opLog) {
        try {
            opLogMapper.insert(opLog);
        } catch (Exception e) {
            log.warn("操作日志写入失败：{}", e.getMessage());
        }
    }

    @Override
    public PageResult<OperationLogVO> page(OperationLogQuery query) {
        LambdaQueryWrapper<SysOpLog> wrapper = new LambdaQueryWrapper<SysOpLog>()
                .like(StringUtils.hasText(query.getModule()), SysOpLog::getModule, query.getModule())
                .eq(StringUtils.hasText(query.getOperationType()),
                        SysOpLog::getOperationType, query.getOperationType())
                .like(StringUtils.hasText(query.getOperatorName()),
                        SysOpLog::getOperatorName, query.getOperatorName())
                .eq(query.getStatus() != null, SysOpLog::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysOpLog::getCreateTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysOpLog::getCreateTime, query.getEndTime())
                .orderByDesc(SysOpLog::getCreateTime)
                .orderByDesc(SysOpLog::getId);
        Page<SysOpLog> page = new Page<>(query.getPageNum(), query.getPageSize());
        opLogMapper.selectPage(page, wrapper);
        return PageResult.of(page, page.getRecords().stream().map(this::toVO).toList());
    }

    @Override
    public OperationLogVO detail(Long id) {
        SysOpLog opLog = opLogMapper.selectById(id);
        if (opLog == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return toVO(opLog);
    }

    @Override
    public void clean(LocalDate beforeDate) {
        if (beforeDate == null) {
            throw new BusinessException("请选择清理日期");
        }
        opLogMapper.deleteBefore(beforeDate.atStartOfDay());
    }

    /**
     * 实体转视图对象。
     *
     * @param opLog 日志实体
     * @return 日志视图
     */
    private OperationLogVO toVO(SysOpLog opLog) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(opLog.getId());
        vo.setModule(opLog.getModule());
        vo.setOperationType(opLog.getOperationType());
        vo.setOperatorId(opLog.getOperatorId());
        vo.setOperatorName(opLog.getOperatorName());
        vo.setDeptName(opLog.getDeptName());
        vo.setRequestMethod(opLog.getRequestMethod());
        vo.setRequestUrl(opLog.getRequestUrl());
        vo.setRequestParam(opLog.getRequestParam());
        vo.setResponseSummary(opLog.getResponseSummary());
        vo.setIp(opLog.getIp());
        vo.setUserAgent(opLog.getUserAgent());
        vo.setStatus(opLog.getStatus());
        vo.setErrorMsg(opLog.getErrorMsg());
        vo.setCostMs(opLog.getCostMs());
        vo.setCreateTime(opLog.getCreateTime());
        return vo;
    }
}
