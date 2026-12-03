package com.enterprise.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.admin.entity.SysOpLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 操作日志 Mapper。
 */
@Mapper
public interface SysOpLogMapper extends BaseMapper<SysOpLog> {

    /**
     * 物理删除指定时间之前的操作日志。
     *
     * @param beforeDate 时间点
     * @return 删除行数
     */
    @Delete("DELETE FROM sys_op_log WHERE create_time < #{beforeDate}")
    int deleteBefore(@Param("beforeDate") LocalDateTime beforeDate);
}
