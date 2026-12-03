package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.enterprise.admin.dto.response.DashboardStatsVO;
import com.enterprise.admin.entity.SysLoginLog;
import com.enterprise.admin.entity.SysRole;
import com.enterprise.admin.entity.SysUser;
import com.enterprise.admin.mapper.SysLoginLogMapper;
import com.enterprise.admin.mapper.SysRoleMapper;
import com.enterprise.admin.mapper.SysUserMapper;
import com.enterprise.admin.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 首页统计服务实现。
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final SysUserMapper userMapper;

    private final SysRoleMapper roleMapper;

    private final SysLoginLogMapper loginLogMapper;

    @Override
    public DashboardStatsVO stats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        DashboardStatsVO vo = new DashboardStatsVO();
        vo.setUserTotal(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()));
        vo.setEnabledUsers(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, 1)));
        vo.setRoleTotal(roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()));
        vo.setTodayLoginCount(loginLogMapper.selectCount(new LambdaQueryWrapper<SysLoginLog>()
                .eq(SysLoginLog::getStatus, 1)
                .ge(SysLoginLog::getLoginTime, todayStart)));
        vo.setTodayLoginFailCount(loginLogMapper.selectCount(new LambdaQueryWrapper<SysLoginLog>()
                .eq(SysLoginLog::getStatus, 0)
                .ge(SysLoginLog::getLoginTime, todayStart)));
        return vo;
    }
}
