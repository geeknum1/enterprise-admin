package com.enterprise.admin.service;

import com.enterprise.admin.dto.query.MenuQuery;
import com.enterprise.admin.dto.request.MenuCreateRequest;
import com.enterprise.admin.dto.request.MenuUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.MenuVO;

import java.util.List;

/**
 * 系统菜单服务。
 */
public interface MenuService {

    /**
     * 查询菜单树，支持名称与状态筛选。
     *
     * @param query 查询条件
     * @return 菜单树
     */
    List<MenuVO> tree(MenuQuery query);

    /**
     * 新增菜单。
     *
     * @param request 新增请求
     * @return 新菜单ID
     */
    Long create(MenuCreateRequest request);

    /**
     * 修改菜单。
     *
     * @param request 修改请求
     */
    void update(MenuUpdateRequest request);

    /**
     * 删除菜单（逻辑删除）。
     *
     * @param id 菜单ID
     */
    void delete(Long id);

    /**
     * 启用或停用菜单。
     *
     * @param id      菜单ID
     * @param request 状态请求
     */
    void updateStatus(Long id, StatusRequest request);
}
