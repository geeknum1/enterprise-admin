package com.enterprise.admin.controller;

import com.enterprise.admin.common.result.Result;
import com.enterprise.admin.dto.request.LoginRequest;
import com.enterprise.admin.dto.request.PasswordUpdateRequest;
import com.enterprise.admin.dto.response.CaptchaVO;
import com.enterprise.admin.dto.response.LoginVO;
import com.enterprise.admin.dto.response.UserInfoVO;
import com.enterprise.admin.service.AuthService;
import com.enterprise.admin.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证")
public class AuthController {

    private final AuthService authService;

    private final CaptchaService captchaService;

    /**
     * 获取图形验证码。
     *
     * @return 验证码标识与图片
     */
    @GetMapping("/captcha")
    @Operation(summary = "获取图形验证码")
    public Result<CaptchaVO> captcha() {
        return Result.success(captchaService.generate());
    }

    /**
     * 账号密码登录。
     *
     * @param request        登录请求
     * @param servletRequest HTTP 请求
     * @return token 与用户基础信息
     */
    @PostMapping("/login")
    @Operation(summary = "账号密码登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return Result.success(authService.login(request, servletRequest));
    }

    /**
     * 获取当前登录用户信息、角色、权限与菜单树。
     *
     * @return 当前用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<UserInfoVO> info() {
        return Result.success(authService.getUserInfo());
    }

    /**
     * 修改当前登录用户密码。
     *
     * @param request 修改密码请求
     * @return 空响应
     */
    @PutMapping("/password")
    @PreAuthorize("@perm.has('profile:password')")
    @Operation(summary = "修改本人密码")
    public Result<Void> updatePassword(@Valid @RequestBody PasswordUpdateRequest request) {
        authService.updatePassword(request);
        return Result.success();
    }

    /**
     * 退出登录。
     *
     * @return 空响应
     */
    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public Result<Void> logout(HttpServletRequest servletRequest) {
        authService.logout(servletRequest);
        return Result.success();
    }
}
