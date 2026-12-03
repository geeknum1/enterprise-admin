package com.enterprise.admin.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 权限校验器，供 @PreAuthorize("@perm.has('...')") 使用。
 */
@Component("perm")
public class PermissionChecker {

    /**
     * 判断当前用户是否拥有指定权限，超级管理员直接放行。
     *
     * @param permission 权限标识
     * @return 是否有权限
     */
    public boolean has(String permission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            return false;
        }
        return loginUser.isSuperAdmin() || loginUser.getPermissions().contains(permission);
    }
}
