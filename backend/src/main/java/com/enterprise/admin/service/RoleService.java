package com.enterprise.admin.service;

import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.dto.query.RoleQuery;
import com.enterprise.admin.dto.request.RoleCreateRequest;
import com.enterprise.admin.dto.request.RoleMenuRequest;
import com.enterprise.admin.dto.request.RoleUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.MenuVO;
import com.enterprise.admin.dto.response.RoleVO;

import java.util.List;

/**
 * 系统角色服务。
 */
public interface RoleService {

    /**
     * 分页条件查询角色。
     *
     * @param query 查询条件
     * @return 角色分页数据
     */
    PageResult<RoleVO> page(RoleQuery query);

    /**
     * 查询角色详情。
     *
     * @param id 角色ID
     * @return 角色详情
     */
    RoleVO detail(Long id);

    /**
     * 新增角色。
     *
     * @param request 新增请求
     * @return 新角色ID
     */
    Long create(RoleCreateRequest request);

    /**
     * 修改角色。
     *
     * @param request 修改请求
     */
    void update(RoleUpdateRequest request);

    /**
     * 删除角色（逻辑删除）。
     *
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 启用或停用角色。
     *
     * @param id      角色ID
     * @param request 状态请求
     */
    void updateStatus(Long id, StatusRequest request);

    /**
     * 查询角色已授权的菜单ID列表。
     *
     * @param id 角色ID
     * @return 菜单ID列表
     */
    List<Long> menuIds(Long id);

    /**
     * 保存角色菜单授权。
     *
     * @param id      角色ID
     * @param request 授权请求
     */
    void assignMenus(Long id, RoleMenuRequest request);

    /**
     * 查询全部启用菜单树，用于授权选择。
     *
     * @return 菜单树
     */
    List<MenuVO> menuTree();
}
