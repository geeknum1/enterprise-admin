package com.enterprise.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.admin.entity.SysLoginLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 登录日志 Mapper。
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    /**
     * 物理删除指定时间之前的登录日志。
     *
     * @param beforeDate 时间点
     * @return 删除行数
     */
    @Delete("DELETE FROM sys_login_log WHERE login_time < #{beforeDate}")
    int deleteBefore(@Param("beforeDate") LocalDateTime beforeDate);
}
