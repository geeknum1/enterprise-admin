package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.admin.common.exception.BusinessException;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.ResultCode;
import com.enterprise.admin.dto.query.RoleQuery;
import com.enterprise.admin.dto.request.RoleCreateRequest;
import com.enterprise.admin.dto.request.RoleMenuRequest;
import com.enterprise.admin.dto.request.RoleUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.MenuVO;
import com.enterprise.admin.dto.response.RoleVO;
import com.enterprise.admin.entity.SysMenu;
import com.enterprise.admin.entity.SysRole;
import com.enterprise.admin.entity.SysRoleMenu;
import com.enterprise.admin.mapper.SysMenuMapper;
import com.enterprise.admin.mapper.SysRoleMapper;
import com.enterprise.admin.mapper.SysRoleMenuMapper;
import com.enterprise.admin.mapper.SysUserRoleMapper;
import com.enterprise.admin.security.LoginUser;
import com.enterprise.admin.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统角色服务实现。
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    /** 超级管理员角色编码 */
    private static final String SUPER_ADMIN_CODE = "SUPER_ADMIN";

    private final SysRoleMapper roleMapper;

    private final SysMenuMapper menuMapper;

    private final SysRoleMenuMapper roleMenuMapper;

    private final SysUserRoleMapper userRoleMapper;

    @Override
    public PageResult<RoleVO> page(RoleQuery query) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(query.getRoleName()), SysRole::getRoleName, query.getRoleName())
                .like(StringUtils.hasText(query.getRoleCode()), SysRole::getRoleCode, query.getRoleCode())
                .eq(query.getStatus() != null, SysRole::getStatus, query.getStatus())
                .orderByAsc(SysRole::getSort)
                .orderByAsc(SysRole::getId);
        Page<SysRole> page = new Page<>(query.getPageNum(), query.getPageSize());
        roleMapper.selectPage(page, wrapper);
        return PageResult.of(page, page.getRecords().stream().map(this::toVO).toList());
    }

    @Override
    public RoleVO detail(Long id) {
        return toVO(getExistingRole(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RoleCreateRequest request) {
        if (roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleName, request.getRoleName())) > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "角色名称已存在");
        }
        if (roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, request.getRoleCode())) > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "角色编码已存在");
        }
        Long operatorId = currentLoginUser().getUserId();
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setSort(request.getSort());
        role.setStatus(request.getStatus());
        role.setBuiltIn(0);
        role.setRemark(request.getRemark());
        role.setCreateBy(operatorId);
        role.setUpdateBy(operatorId);
        roleMapper.insert(role);
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RoleUpdateRequest request) {
        SysRole existing = getExistingRole(request.getId());
        if (roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleName, request.getRoleName())
                .ne(SysRole::getId, existing.getId())) > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "角色名称已存在");
        }
        if (SUPER_ADMIN_CODE.equals(existing.getRoleCode()) && Integer.valueOf(0).equals(request.getStatus())) {
            throw new BusinessException("内置超级管理员角色不可停用");
        }
        roleMapper.update(null, new LambdaUpdateWrapper<SysRole>()
                .eq(SysRole::getId, existing.getId())
                .set(SysRole::getRoleName, request.getRoleName())
                .set(SysRole::getSort, request.getSort())
                .set(SysRole::getStatus, request.getStatus())
                .set(SysRole::getRemark, request.getRemark())
                .set(SysRole::getUpdateBy, currentLoginUser().getUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysRole role = getExistingRole(id);
        if (Integer.valueOf(1).equals(role.getBuiltIn())) {
            throw new BusinessException("内置角色不可删除");
        }
        if (userRoleMapper.countByRoleId(id) > 0) {
            throw new BusinessException(ResultCode.RELATED_DATA_EXISTS.getCode(), "请先移除该角色下的用户");
        }
        roleMapper.deleteById(id);
        roleMenuMapper.deleteByRoleId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, StatusRequest request) {
        SysRole role = getExistingRole(id);
        if (SUPER_ADMIN_CODE.equals(role.getRoleCode()) && Integer.valueOf(0).equals(request.getStatus())) {
            throw new BusinessException("内置超级管理员角色不可停用");
        }
        roleMapper.update(null, new LambdaUpdateWrapper<SysRole>()
                .eq(SysRole::getId, id)
                .set(SysRole::getStatus, request.getStatus())
                .set(SysRole::getUpdateBy, currentLoginUser().getUserId()));
    }

    @Override
    public List<Long> menuIds(Long id) {
        getExistingRole(id);
        return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, id))
                .stream().map(SysRoleMenu::getMenuId).distinct().toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long id, RoleMenuRequest request) {
        SysRole role = getExistingRole(id);
        if (SUPER_ADMIN_CODE.equals(role.getRoleCode())) {
            throw new BusinessException("超级管理员默认拥有全部权限，无需分配");
        }
        Map<Long, SysMenu> menuMap = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>())
                .stream().collect(Collectors.toMap(SysMenu::getId, Function.identity()));
        Set<Long> menuIds = new LinkedHashSet<>();
        for (Long menuId : request.getMenuIds() == null ? List.<Long>of() : request.getMenuIds()) {
            SysMenu menu = menuMap.get(menuId);
            if (menu == null) {
                continue;
            }
            menuIds.add(menuId);
            Long parentId = menu.getParentId();
            while (parentId != null && parentId != 0) {
                SysMenu parent = menuMap.get(parentId);
                if (parent == null) {
                    break;
                }
                menuIds.add(parent.getId());
                parentId = parent.getParentId();
            }
        }
        roleMenuMapper.deleteByRoleId(id);
        Long operatorId = currentLoginUser().getUserId();
        for (Long menuId : menuIds) {
            SysRoleMenu relation = new SysRoleMenu();
            relation.setRoleId(id);
            relation.setMenuId(menuId);
            relation.setCreateBy(operatorId);
            relation.setUpdateBy(operatorId);
            roleMenuMapper.insert(relation);
        }
    }

    @Override
    public List<MenuVO> menuTree() {
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1)
                .orderByAsc(SysMenu::getSort)
                .orderByAsc(SysMenu::getId));
        List<MenuVO> nodes = menus.stream().map(this::toMenuVO).toList();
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
     * 查询存在且未删除的角色。
     *
     * @param id 角色ID
     * @return 角色
     */
    private SysRole getExistingRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return role;
    }

    /**
     * 角色实体转视图对象。
     *
     * @param role 角色
     * @return 角色视图
     */
    private RoleVO toVO(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setRoleName(role.getRoleName());
        vo.setRoleCode(role.getRoleCode());
        vo.setSort(role.getSort());
        vo.setStatus(role.getStatus());
        vo.setBuiltIn(role.getBuiltIn());
        vo.setRemark(role.getRemark());
        vo.setCreateTime(role.getCreateTime());
        return vo;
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
        vo.setStatus(menu.getStatus());
        return vo;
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
}
