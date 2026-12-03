package com.enterprise.admin.service;

import com.enterprise.admin.dto.query.DeptQuery;
import com.enterprise.admin.dto.request.DeptCreateRequest;
import com.enterprise.admin.dto.request.DeptUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.DeptVO;

import java.util.List;

/**
 * 系统部门服务。
 */
public interface DeptService {

    /**
     * 查询部门树。
     *
     * @param query 查询条件
     * @return 部门树
     */
    List<DeptVO> tree(DeptQuery query);

    /**
     * 新增部门。
     *
     * @param request 新增请求
     * @return 新部门ID
     */
    Long create(DeptCreateRequest request);

    /**
     * 修改部门。
     *
     * @param request 修改请求
     */
    void update(DeptUpdateRequest request);

    /**
     * 删除部门（逻辑删除）。
     *
     * @param id 部门ID
     */
    void delete(Long id);

    /**
     * 启用或停用部门。
     *
     * @param id      部门ID
     * @param request 状态请求
     */
    void updateStatus(Long id, StatusRequest request);
}
