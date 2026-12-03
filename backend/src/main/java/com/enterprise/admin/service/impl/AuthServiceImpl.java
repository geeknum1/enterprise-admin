package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.enterprise.admin.common.exception.BusinessException;
import com.enterprise.admin.common.result.ResultCode;
import com.enterprise.admin.common.util.IpUtils;
import com.enterprise.admin.dto.request.LoginRequest;
import com.enterprise.admin.dto.request.PasswordUpdateRequest;
import com.enterprise.admin.dto.response.LoginVO;
import com.enterprise.admin.dto.response.MenuVO;
import com.enterprise.admin.dto.response.UserInfoVO;
import com.enterprise.admin.entity.SysDept;
import com.enterprise.admin.entity.SysLoginLog;
import com.enterprise.admin.entity.SysMenu;
import com.enterprise.admin.entity.SysRole;
import com.enterprise.admin.entity.SysRoleMenu;
import com.enterprise.admin.entity.SysUser;
import com.enterprise.admin.entity.SysUserRole;
import com.enterprise.admin.mapper.SysDeptMapper;
import com.enterprise.admin.mapper.SysLoginLogMapper;
import com.enterprise.admin.mapper.SysMenuMapper;
import com.enterprise.admin.mapper.SysRoleMapper;
import com.enterprise.admin.mapper.SysRoleMenuMapper;
import com.enterprise.admin.mapper.SysUserMapper;
import com.enterprise.admin.mapper.SysUserRoleMapper;
import com.enterprise.admin.security.JwtTokenProvider;
import com.enterprise.admin.security.LoginUser;
import com.enterprise.admin.service.AuthService;
import com.enterprise.admin.service.CaptchaService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 认证服务实现。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /** 超级管理员角色编码 */
    private static final String SUPER_ADMIN_CODE = "SUPER_ADMIN";

    /** 菜单类型：目录 */
    private static final String MENU_TYPE_DIRECTORY = "M";

    /** 菜单类型：菜单 */
    private static final String MENU_TYPE_MENU = "C";

    private final SysUserMapper userMapper;

    private final SysRoleMapper roleMapper;

    private final SysMenuMapper menuMapper;

    private final SysUserRoleMapper userRoleMapper;

    private final SysRoleMenuMapper roleMenuMapper;

    private final SysLoginLogMapper loginLogMapper;

    private final SysDeptMapper deptMapper;

    private final JwtTokenProvider jwtTokenProvider;

    private final PasswordEncoder passwordEncoder;

    private final CaptchaService captchaService;

    @Value("${captcha.enabled:false}")
    private boolean captchaEnabled;

    @Override
    public LoginVO login(LoginRequest request, HttpServletRequest servletRequest) {
        String username = request.getUsername();
        String ip = IpUtils.getClientIp(servletRequest);
        String userAgent = servletRequest.getHeader("User-Agent");
        String browser = resolveBrowser(userAgent);
        String os = resolveOs(userAgent);

        boolean captchaProvided = StringUtils.hasText(request.getCaptchaKey())
                || StringUtils.hasText(request.getCaptchaCode());
        if (captchaEnabled || captchaProvided) {
            if (!captchaService.validate(request.getCaptchaKey(), request.getCaptchaCode())) {
                saveLoginLog(username, ip, browser, os, 0, "验证码错误");
                throw new BusinessException("验证码错误或已过期");
            }
        }

        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null) {
            saveLoginLog(username, ip, browser, os, 0, "用户名不存在");
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            saveLoginLog(username, ip, browser, os, 0, "账号已停用");
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        long failedCount = loginLogMapper.selectCount(new LambdaQueryWrapper<SysLoginLog>()
                .eq(SysLoginLog::getUsername, username)
                .eq(SysLoginLog::getIp, ip)
                .eq(SysLoginLog::getStatus, 0)
                .ge(SysLoginLog::getLoginTime, LocalDateTime.now().minusMinutes(10)));
        if (failedCount >= 5) {
            saveLoginLog(username, ip, browser, os, 0, "账号锁定");
            throw new BusinessException(ResultCode.LOGIN_LOCKED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            saveLoginLog(username, ip, browser, os, 0, "密码错误");
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getTokenVersion());
        updateLoginInfo(user.getId(), ip);
        saveLoginLog(username, ip, browser, os, 1, "登录成功");

        List<SysRole> roles = loadRoles(user.getId());
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtTokenProvider.getExpireSeconds());
        LoginVO.User userInfo = new LoginVO.User();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNickname(user.getNickname());
        userInfo.setDeptName(getDeptName(user.getDeptId()));
        userInfo.setRoles(roles.stream().map(SysRole::getRoleCode).toList());
        vo.setUser(userInfo);
        return vo;
    }

    @Override
    public UserInfoVO getUserInfo() {
        LoginUser loginUser = currentLoginUser();
        SysUser user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        List<SysRole> roles = loadRoles(user.getId());
        boolean superAdmin = isSuperAdmin(roles);
        List<SysMenu> menus = loadMenus(roles, superAdmin);

        UserInfoVO vo = new UserInfoVO();
        UserInfoVO.UserProfile profile = new UserInfoVO.UserProfile();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setNickname(user.getNickname());
        profile.setDeptId(user.getDeptId());
        profile.setDeptName(getDeptName(user.getDeptId()));
        profile.setMobile(user.getMobile());
        profile.setEmail(user.getEmail());
        vo.setUser(profile);
        vo.setRoles(roles.stream().map(role -> {
            UserInfoVO.RoleInfo info = new UserInfoVO.RoleInfo();
            info.setId(role.getId());
            info.setRoleName(role.getRoleName());
            info.setRoleCode(role.getRoleCode());
            return info;
        }).toList());
        vo.setPermissions(superAdmin
                ? List.of("*:*:*")
                : menus.stream()
                        .map(SysMenu::getPermissionCode)
                        .filter(StringUtils::hasText)
                        .distinct()
                        .toList());
        vo.setMenus(buildMenuTree(menus));
        return vo;
    }

    @Override
    public void updatePassword(PasswordUpdateRequest request) {
        LoginUser loginUser = currentLoginUser();
        SysUser user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与旧密码相同");
        }
        int nextVersion = user.getTokenVersion() == null ? 1 : user.getTokenVersion() + 1;
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getPassword, passwordEncoder.encode(request.getNewPassword()))
                .set(SysUser::getTokenVersion, nextVersion)
                .set(SysUser::getUpdateBy, loginUser.getUserId()));
    }

    @Override
    public void logout(HttpServletRequest servletRequest) {
        LoginUser loginUser = currentLoginUser();
        SysUser user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            return;
        }
        int nextVersion = user.getTokenVersion() == null ? 1 : user.getTokenVersion() + 1;
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getTokenVersion, nextVersion));
        String userAgent = servletRequest.getHeader("User-Agent");
        saveLoginLog(user.getUsername(), IpUtils.getClientIp(servletRequest),
                resolveBrowser(userAgent), resolveOs(userAgent), 1, "退出登录");
    }

    @Override
    public LoginUser loadLoginUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            return null;
        }
        List<SysRole> roles = loadRoles(userId);
        boolean superAdmin = isSuperAdmin(roles);
        List<SysMenu> menus = loadMenus(roles, superAdmin);
        Set<String> permissions = superAdmin
                ? Set.of("*:*:*")
                : menus.stream()
                        .map(SysMenu::getPermissionCode)
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toCollection(LinkedHashSet::new));
        return new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getDeptId(),
                user.getStatus(), user.getTokenVersion(), superAdmin, permissions,
                roles.stream().map(SysRole::getRoleCode).toList());
    }

    /**
     * 获取当前登录用户。
     *
     * @return 登录用户
     */
    private LoginUser currentLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return loginUser;
    }

    /**
     * 查询用户拥有的启用角色。
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    private List<SysRole> loadRoles(Long userId) {
        List<SysUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));
        if (relations.isEmpty()) {
            return List.of();
        }
        List<Long> roleIds = relations.stream().map(SysUserRole::getRoleId).distinct().toList();
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort)
                .orderByAsc(SysRole::getId));
    }

    /**
     * 查询用户可见的菜单（包含按钮，用于提取权限标识）。
     *
     * @param roles      用户角色
     * @param superAdmin 是否超级管理员
     * @return 菜单列表
     */
    private List<SysMenu> loadMenus(List<SysRole> roles, boolean superAdmin) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1);
        if (!superAdmin) {
            if (roles.isEmpty()) {
                return List.of();
            }
            List<Long> roleIds = roles.stream().map(SysRole::getId).toList();
            List<SysRoleMenu> relations = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                    .in(SysRoleMenu::getRoleId, roleIds));
            List<Long> menuIds = relations.stream().map(SysRoleMenu::getMenuId).distinct().toList();
            if (menuIds.isEmpty()) {
                return List.of();
            }
            wrapper.in(SysMenu::getId, menuIds);
        }
        wrapper.orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId);
        return menuMapper.selectList(wrapper);
    }

    /**
     * 判断是否超级管理员。
     *
     * @param roles 角色列表
     * @return 是否超级管理员
     */
    private boolean isSuperAdmin(List<SysRole> roles) {
        return roles.stream().anyMatch(role -> SUPER_ADMIN_CODE.equals(role.getRoleCode()));
    }

    /**
     * 构建菜单树，仅保留目录与菜单节点。
     *
     * @param menus 菜单列表
     * @return 菜单树
     */
    private List<MenuVO> buildMenuTree(List<SysMenu> menus) {
        List<MenuVO> nodes = menus.stream()
                .filter(menu -> MENU_TYPE_DIRECTORY.equals(menu.getMenuType())
                        || MENU_TYPE_MENU.equals(menu.getMenuType()))
                .map(this::toMenuVO)
                .toList();
        Map<Long, MenuVO> nodeMap = nodes.stream()
                .collect(Collectors.toMap(MenuVO::getId, Function.identity()));
        List<MenuVO> roots = new ArrayList<>();
        for (MenuVO node : nodes) {
            MenuVO parent = node.getParentId() == null ? null : nodeMap.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    /**
     * 菜单实体转树节点。
     *
     * @param menu 菜单实体
     * @return 树节点
     */
    private MenuVO toMenuVO(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setMenuName(menu.getMenuName());
        vo.setMenuType(menu.getMenuType());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setPermissionCode(menu.getPermissionCode());
        vo.setIcon(menu.getIcon());
        vo.setSort(menu.getSort());
        vo.setVisible(menu.getVisible());
        return vo;
    }

    /**
     * 查询部门名称。
     *
     * @param deptId 部门ID
     * @return 部门名称，部门不存在时返回 null
     */
    private String getDeptName(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectById(deptId);
        return dept == null ? null : dept.getDeptName();
    }

    /**
     * 更新最后登录时间与 IP。
     *
     * @param userId 用户ID
     * @param ip     登录IP
     */
    private void updateLoginInfo(Long userId, String ip) {
        SysUser update = new SysUser();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        update.setLastLoginIp(ip);
        userMapper.updateById(update);
    }

    /**
     * 写入登录日志。
     *
     * @param username 用户名
     * @param ip       登录IP
     * @param browser  浏览器
     * @param os       操作系统
     * @param status   状态：1-成功，0-失败
     * @param message  结果描述
     */
    private void saveLoginLog(String username, String ip, String browser, String os,
                              Integer status, String message) {
        SysLoginLog log = new SysLoginLog();
        log.setUsername(username);
        log.setIp(ip);
        log.setBrowser(browser);
        log.setOs(os);
        log.setStatus(status);
        log.setMessage(message);
        log.setLoginTime(LocalDateTime.now());
        loginLogMapper.insert(log);
    }

    /**
     * 从 User-Agent 中解析浏览器名称。
     *
     * @param userAgent 浏览器标识
     * @return 浏览器名称
     */
    private String resolveBrowser(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return null;
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("edg/")) {
            return "Edge";
        }
        if (ua.contains("chrome/")) {
            return "Chrome";
        }
        if (ua.contains("firefox/")) {
            return "Firefox";
        }
        if (ua.contains("safari/")) {
            return "Safari";
        }
        return userAgent.length() > 100 ? userAgent.substring(0, 100) : userAgent;
    }

    /**
     * 从 User-Agent 中解析操作系统。
     *
     * @param userAgent 浏览器标识
     * @return 操作系统名称
     */
    private String resolveOs(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return null;
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("windows")) {
            return "Windows";
        }
        if (ua.contains("android")) {
            return "Android";
        }
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ios")) {
            return "iOS";
        }
        if (ua.contains("mac os")) {
            return "macOS";
        }
        if (ua.contains("linux")) {
            return "Linux";
        }
        return null;
    }
}
