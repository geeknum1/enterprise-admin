package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.enterprise.admin.common.exception.BusinessException;
import com.enterprise.admin.common.result.ResultCode;
import com.enterprise.admin.dto.query.MenuQuery;
import com.enterprise.admin.dto.request.MenuCreateRequest;
import com.enterprise.admin.dto.request.MenuUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.MenuVO;
import com.enterprise.admin.entity.SysMenu;
import com.enterprise.admin.mapper.SysMenuMapper;
import com.enterprise.admin.mapper.SysRoleMenuMapper;
import com.enterprise.admin.security.LoginUser;
import com.enterprise.admin.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现。
 */
@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private static final String TYPE_DIRECTORY = "M";

    private static final String TYPE_MENU = "C";

    private static final String TYPE_BUTTON = "B";

    /** 内置核心菜单ID，不允许删除 */
    private static final Set<Long> CORE_MENU_IDS = Set.of(1L, 2L, 100L, 200L);

    private final SysMenuMapper menuMapper;

    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<MenuVO> tree(MenuQuery query) {
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .like(StringUtils.hasText(query.getMenuName()), SysMenu::getMenuName, query.getMenuName())
                .eq(query.getStatus() != null, SysMenu::getStatus, query.getStatus())
                .orderByAsc(SysMenu::getSort)
                .orderByAsc(SysMenu::getId));
        return buildTree(menus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(MenuCreateRequest request) {
        validate(null, request.getParentId(), request.getMenuType(), request.getMenuName(),
                request.getPath(), request.getComponent(), request.getPermissionCode(), false);
        Long operatorId = currentLoginUser().getUserId();
        SysMenu menu = new SysMenu();
        menu.setParentId(normalizeParentId(request.getParentId()));
        menu.setMenuName(request.getMenuName());
        menu.setMenuType(request.getMenuType());
        menu.setPath(request.getPath());
        menu.setComponent(request.getComponent());
        menu.setPermissionCode(request.getPermissionCode());
        menu.setIcon(request.getIcon());
        menu.setSort(request.getSort());
        menu.setVisible(TYPE_BUTTON.equals(request.getMenuType()) ? 1 : request.getVisible());
        menu.setStatus(request.getStatus());
        menu.setCreateBy(operatorId);
        menu.setUpdateBy(operatorId);
        menuMapper.insert(menu);
        return menu.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MenuUpdateRequest request) {
        SysMenu existing = getExistingMenu(request.getId());
        if (!existing.getMenuType().equals(request.getMenuType())) {
            throw new BusinessException("菜单类型创建后不可修改");
        }
        validate(request.getId(), request.getParentId(), request.getMenuType(), request.getMenuName(),
                request.getPath(), request.getComponent(), request.getPermissionCode(), true);
        menuMapper.update(null, new LambdaUpdateWrapper<SysMenu>()
                .eq(SysMenu::getId, request.getId())
                .set(SysMenu::getParentId, normalizeParentId(request.getParentId()))
                .set(SysMenu::getMenuName, request.getMenuName())
                .set(SysMenu::getPath, request.getPath())
                .set(SysMenu::getComponent, request.getComponent())
                .set(SysMenu::getPermissionCode, request.getPermissionCode())
                .set(SysMenu::getIcon, request.getIcon())
                .set(SysMenu::getSort, request.getSort())
                .set(SysMenu::getVisible, TYPE_BUTTON.equals(request.getMenuType()) ? 1 : request.getVisible())
                .set(SysMenu::getStatus, request.getStatus())
                .set(SysMenu::getUpdateBy, currentLoginUser().getUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getExistingMenu(id);
        if (menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, id)) > 0) {
            throw new BusinessException(ResultCode.RELATED_DATA_EXISTS.getCode(), "存在下级菜单，无法删除");
        }
        if (CORE_MENU_IDS.contains(id)) {
            throw new BusinessException("内置核心菜单不允许删除");
        }
        menuMapper.deleteById(id);
        roleMenuMapper.deleteByMenuId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, StatusRequest request) {
        getExistingMenu(id);
        menuMapper.update(null, new LambdaUpdateWrapper<SysMenu>()
                .eq(SysMenu::getId, id)
                .set(SysMenu::getStatus, request.getStatus())
                .set(SysMenu::getUpdateBy, currentLoginUser().getUserId()));
    }

    /**
     * 校验菜单参数。
     *
     * @param id             菜单ID，新增时为 null
     * @param parentId       上级菜单ID
     * @param menuType       菜单类型
     * @param menuName       菜单名称
     * @param path           路由路径
     * @param component      组件路径
     * @param permissionCode 权限标识
     * @param update         是否为修改
     */
    private void validate(Long id, Long parentId, String menuType, String menuName,
                          String path, String component, String permissionCode, boolean update) {
        long parent = normalizeParentId(parentId);
        if (TYPE_BUTTON.equals(menuType)) {
            if (parent == 0) {
                throw new BusinessException("按钮必须选择所属菜单");
            }
            if (!StringUtils.hasText(permissionCode)) {
                throw new BusinessException("按钮的权限标识不能为空");
            }
        }
        if (TYPE_DIRECTORY.equals(menuType) && !StringUtils.hasText(path)) {
            throw new BusinessException("目录的路由路径不能为空");
        }
        if (TYPE_MENU.equals(menuType)) {
            if (!StringUtils.hasText(path)) {
                throw new BusinessException("菜单的路由路径不能为空");
            }
            if (!StringUtils.hasText(component)) {
                throw new BusinessException("菜单的组件路径不能为空");
            }
        }

        if (parent != 0) {
            SysMenu parentMenu = menuMapper.selectById(parent);
            if (parentMenu == null) {
                throw new BusinessException("上级菜单不存在");
            }
            if (TYPE_BUTTON.equals(parentMenu.getMenuType())) {
                throw new BusinessException("按钮不能作为上级菜单");
            }
            if (TYPE_MENU.equals(menuType) && !TYPE_DIRECTORY.equals(parentMenu.getMenuType())) {
                throw new BusinessException("菜单的上级只能是目录");
            }
            if (TYPE_BUTTON.equals(menuType) && !TYPE_MENU.equals(parentMenu.getMenuType())) {
                throw new BusinessException("按钮的上级只能是菜单");
            }
            if (TYPE_DIRECTORY.equals(menuType) && !TYPE_DIRECTORY.equals(parentMenu.getMenuType())) {
                throw new BusinessException("目录的上级只能是目录");
            }
            if (update && isDescendant(parent, id)) {
                throw new BusinessException("上级菜单不能选择自己或自己的下级");
            }
        }

        if (StringUtils.hasText(path) && menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getPath, path)
                .ne(update, SysMenu::getId, id)) > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "路由路径已存在");
        }
        if (StringUtils.hasText(permissionCode) && menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getPermissionCode, permissionCode)
                .ne(update, SysMenu::getId, id)) > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "权限标识已存在");
        }
    }

    /**
     * 判断 parentId 是否为 menuId 的下级。
     *
     * @param parentId 待校验的上级ID
     * @param menuId   当前菜单ID
     * @return 是否为其下级
     */
    private boolean isDescendant(Long parentId, Long menuId) {
        if (menuId == null) {
            return false;
        }
        Map<Long, SysMenu> menuMap = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>())
                .stream().collect(Collectors.toMap(SysMenu::getId, Function.identity()));
        Long current = parentId;
        while (current != null && current != 0) {
            if (current.equals(menuId)) {
                return true;
            }
            SysMenu menu = menuMap.get(current);
            current = menu == null ? 0L : menu.getParentId();
        }
        return false;
    }

    /**
     * 查询存在且未删除的菜单。
     *
     * @param id 菜单ID
     * @return 菜单
     */
    private SysMenu getExistingMenu(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return menu;
    }

    /**
     * 上级ID为空时按顶级处理。
     *
     * @param parentId 上级ID
     * @return 规范化后的上级ID
     */
    private long normalizeParentId(Long parentId) {
        return parentId == null ? 0L : parentId;
    }

    /**
     * 构建菜单树。
     *
     * @param menus 菜单列表
     * @return 菜单树
     */
    private List<MenuVO> buildTree(List<SysMenu> menus) {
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
     * 菜单实体转视图对象。
     *
     * @param menu 菜单实体
     * @return 菜单视图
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
