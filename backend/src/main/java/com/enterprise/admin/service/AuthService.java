package com.enterprise.admin.service;

import com.enterprise.admin.dto.request.LoginRequest;
import com.enterprise.admin.dto.request.PasswordUpdateRequest;
import com.enterprise.admin.dto.response.LoginVO;
import com.enterprise.admin.dto.response.UserInfoVO;
import com.enterprise.admin.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 认证服务。
 */
public interface AuthService {

    /**
     * 账号密码登录。
     *
     * @param request        登录请求
     * @param servletRequest HTTP 请求，用于获取客户端 IP
     * @return 登录响应，包含 token 与用户信息
     */
    LoginVO login(LoginRequest request, HttpServletRequest servletRequest);

    /**
     * 获取当前登录用户信息、角色、权限与菜单树。
     *
     * @return 当前用户信息
     */
    UserInfoVO getUserInfo();

    /**
     * 按用户ID加载登录用户，供 JWT 过滤器使用。
     *
     * @param userId 用户ID
     * @return 登录用户，用户不存在或已停用时返回 null
     */
    LoginUser loadLoginUser(Long userId);

    /**
     * 修改当前登录用户密码，成功后使该用户全部会话失效。
     *
     * @param request 修改密码请求
     */
    void updatePassword(PasswordUpdateRequest request);

    /**
     * 退出登录，使当前用户全部会话失效并记录登录日志。
     *
     * @param servletRequest HTTP 请求
     */
    void logout(HttpServletRequest servletRequest);
}
