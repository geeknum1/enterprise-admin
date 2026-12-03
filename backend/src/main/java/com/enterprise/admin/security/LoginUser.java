package com.enterprise.admin.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 登录用户信息，存放于 SecurityContext。
 */
@Getter
public class LoginUser implements UserDetails {

    /** 用户ID */
    private final Long userId;

    /** 用户名 */
    private final String username;

    /** 姓名 */
    private final String nickname;

    /** 部门ID */
    private final Long deptId;

    /** 状态：1-启用，0-停用 */
    private final Integer status;

    /** Token版本号 */
    private final Integer tokenVersion;

    /** 是否超级管理员 */
    private final boolean superAdmin;

    /** 权限标识集合 */
    private final Set<String> permissions;

    /** 角色编码列表 */
    private final List<String> roleCodes;

    public LoginUser(Long userId, String username, String nickname, Long deptId, Integer status,
                     Integer tokenVersion, boolean superAdmin, Set<String> permissions, List<String> roleCodes) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.deptId = deptId;
        this.status = status;
        this.tokenVersion = tokenVersion;
        this.superAdmin = superAdmin;
        this.permissions = permissions;
        this.roleCodes = roleCodes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return permissions.stream().map(SimpleGrantedAuthority::new).toList();
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Integer.valueOf(1).equals(status);
    }
}
