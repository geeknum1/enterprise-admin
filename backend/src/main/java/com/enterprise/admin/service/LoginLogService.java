package com.enterprise.admin.service;

import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.dto.query.LoginLogQuery;
import com.enterprise.admin.dto.response.LoginLogVO;

import java.time.LocalDate;

/**
 * 登录日志服务。
 */
public interface LoginLogService {

    /**
     * 分页查询登录日志。
     *
     * @param query 查询条件
     * @return 登录日志分页数据
     */
    PageResult<LoginLogVO> page(LoginLogQuery query);

    /**
     * 清理指定日期之前的登录日志。
     *
     * @param beforeDate 日期
     */
    void cleanBefore(LocalDate beforeDate);
}
