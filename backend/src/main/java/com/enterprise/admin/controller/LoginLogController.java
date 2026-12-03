package com.enterprise.admin.controller;

import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.query.LoginLogQuery;
import com.enterprise.admin.dto.response.LoginLogVO;
import com.enterprise.admin.service.LoginLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录日志接口。
 */
@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
@Tag(name = "登录日志")
public class LoginLogController {

    private final LoginLogService loginLogService;

    /**
     * 分页查询登录日志。
     *
     * @param query 查询条件
     * @return 登录日志分页数据
     */
    @GetMapping("/logins")
    @PreAuthorize("@perm.has('monitor:login-log:list')")
    @Operation(summary = "分页查询登录日志")
    public Result<PageResult<LoginLogVO>> page(LoginLogQuery query) {
        return Result.success(loginLogService.page(query));
    }
}
