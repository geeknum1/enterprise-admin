package com.enterprise.admin.service;

import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.dto.query.UserQuery;
import com.enterprise.admin.dto.request.PasswordResetRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.request.UserCreateRequest;
import com.enterprise.admin.dto.request.UserUpdateRequest;
import com.enterprise.admin.dto.response.DeptOptionVO;
import com.enterprise.admin.dto.response.RoleOptionVO;
import com.enterprise.admin.dto.response.UserVO;

import java.util.List;

/**
 * 系统用户服务。
 */
public interface SysUserService {

    /**
     * 分页条件查询用户。
     *
     * @param query 查询条件
     * @return 用户分页数据
     */
    PageResult<UserVO> page(UserQuery query);

    /**
     * 查询用户详情，包含角色ID列表。
     *
     * @param id 用户ID
     * @return 用户详情
     */
    UserVO detail(Long id);

    /**
     * 新增用户。
     *
     * @param request 新增请求
     * @return 新用户ID
     */
    Long create(UserCreateRequest request);

    /**
     * 修改用户。
     *
     * @param request 修改请求
     */
    void update(UserUpdateRequest request);

    /**
     * 删除用户（逻辑删除）。
     *
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 重置用户密码，并使该用户全部会话失效。
     *
     * @param id      用户ID
     * @param request 重置密码请求
     */
    void resetPassword(Long id, PasswordResetRequest request);

    /**
     * 启用或停用用户。
     *
     * @param id      用户ID
     * @param request 状态请求
     */
    void updateStatus(Long id, StatusRequest request);

    /**
     * 查询启用状态的部门下拉选项。
     *
     * @return 部门选项列表
     */
    List<DeptOptionVO> deptOptions();

    /**
     * 查询启用状态的角色下拉选项。
     *
     * @return 角色选项列表
     */
    List<RoleOptionVO> roleOptions();
}
