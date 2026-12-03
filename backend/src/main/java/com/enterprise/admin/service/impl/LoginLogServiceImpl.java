package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.dto.query.LoginLogQuery;
import com.enterprise.admin.dto.response.LoginLogVO;
import com.enterprise.admin.entity.SysLoginLog;
import com.enterprise.admin.mapper.SysLoginLogMapper;
import com.enterprise.admin.service.LoginLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

/**
 * 登录日志服务实现。
 */
@Service
@RequiredArgsConstructor
public class LoginLogServiceImpl implements LoginLogService {

    private final SysLoginLogMapper loginLogMapper;

    @Override
    public PageResult<LoginLogVO> page(LoginLogQuery query) {
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<SysLoginLog>()
                .like(StringUtils.hasText(query.getUsername()), SysLoginLog::getUsername, query.getUsername())
                .like(StringUtils.hasText(query.getIp()), SysLoginLog::getIp, query.getIp())
                .eq(query.getStatus() != null, SysLoginLog::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysLoginLog::getLoginTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysLoginLog::getLoginTime, query.getEndTime())
                .orderByDesc(SysLoginLog::getLoginTime)
                .orderByDesc(SysLoginLog::getId);
        Page<SysLoginLog> page = new Page<>(query.getPageNum(), query.getPageSize());
        loginLogMapper.selectPage(page, wrapper);
        return PageResult.of(page, page.getRecords().stream().map(this::toVO).toList());
    }

    @Override
    public void cleanBefore(LocalDate beforeDate) {
        if (beforeDate == null) {
            return;
        }
        loginLogMapper.deleteBefore(beforeDate.atStartOfDay());
    }

    /**
     * 实体转视图对象。
     *
     * @param loginLog 登录日志实体
     * @return 登录日志视图
     */
    private LoginLogVO toVO(SysLoginLog loginLog) {
        LoginLogVO vo = new LoginLogVO();
        vo.setId(loginLog.getId());
        vo.setUsername(loginLog.getUsername());
        vo.setIp(loginLog.getIp());
        vo.setLocation(loginLog.getLocation());
        vo.setBrowser(loginLog.getBrowser());
        vo.setOs(loginLog.getOs());
        vo.setStatus(loginLog.getStatus());
        vo.setMessage(loginLog.getMessage());
        vo.setLoginTime(loginLog.getLoginTime());
        return vo;
    }
}
