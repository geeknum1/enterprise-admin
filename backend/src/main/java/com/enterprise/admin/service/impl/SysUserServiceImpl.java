package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.admin.common.exception.BusinessException;
import com.enterprise.admin.common.result.PageResult;
import com.enterprise.admin.common.result.ResultCode;
import com.enterprise.admin.dto.query.UserQuery;
import com.enterprise.admin.dto.request.PasswordResetRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.request.UserCreateRequest;
import com.enterprise.admin.dto.request.UserUpdateRequest;
import com.enterprise.admin.dto.response.DeptOptionVO;
import com.enterprise.admin.dto.response.RoleOptionVO;
import com.enterprise.admin.dto.response.UserVO;
import com.enterprise.admin.entity.SysDept;
import com.enterprise.admin.entity.SysRole;
import com.enterprise.admin.entity.SysUser;
import com.enterprise.admin.entity.SysUserRole;
import com.enterprise.admin.mapper.SysDeptMapper;
import com.enterprise.admin.mapper.SysRoleMapper;
import com.enterprise.admin.mapper.SysUserMapper;
import com.enterprise.admin.mapper.SysUserRoleMapper;
import com.enterprise.admin.security.LoginUser;
import com.enterprise.admin.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户服务实现。
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    /** 内置超级管理员用户名 */
    private static final String SUPER_ADMIN_USERNAME = "admin";

    private final SysUserMapper userMapper;

    private final SysRoleMapper roleMapper;

    private final SysUserRoleMapper userRoleMapper;

    private final SysDeptMapper deptMapper;

    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(query.getUsername()), SysUser::getUsername, query.getUsername())
                .like(StringUtils.hasText(query.getNickname()), SysUser::getNickname, query.getNickname())
                .like(StringUtils.hasText(query.getMobile()), SysUser::getMobile, query.getMobile())
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysUser::getCreateTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysUser::getCreateTime, query.getEndTime())
                .orderByAsc(SysUser::getId);
        if (query.getDeptId() != null) {
            if (Boolean.TRUE.equals(query.getIncludeChildDept())) {
                List<Long> deptIds = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                                .select(SysDept::getId)
                                .and(item -> item.eq(SysDept::getId, query.getDeptId())
                                        .or()
                                        .apply("FIND_IN_SET({0}, ancestors)", query.getDeptId())))
                        .stream().map(SysDept::getId).toList();
                if (deptIds.isEmpty()) {
                    return new PageResult<>(List.of(), 0L,
                            query.getPageNum().longValue(), query.getPageSize().longValue());
                }
                wrapper.in(SysUser::getDeptId, deptIds);
            } else {
                wrapper.eq(SysUser::getDeptId, query.getDeptId());
            }
        }
        Page<SysUser> page = new Page<>(query.getPageNum(), query.getPageSize());
        userMapper.selectPage(page, wrapper);
        return PageResult.of(page, buildUserVOList(page.getRecords()));
    }

    @Override
    public UserVO detail(Long id) {
        SysUser user = getExistingUser(id);
        List<SysRole> roles = loadRolesByUserIds(List.of(id)).getOrDefault(id, List.of());
        Map<Long, SysDept> deptMap = loadDeptMap(List.of(user));
        UserVO vo = toUserVO(user, roles, deptMap, false);
        vo.setRoleIds(roles.stream().map(SysRole::getId).toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(UserCreateRequest request) {
        if (userMapper.countByUsernameIncludeDeleted(request.getUsername()) > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "用户名已存在");
        }
        validateDept(request.getDeptId());
        List<Long> roleIds = validateRoles(request.getRoleIds());
        Long operatorId = currentLoginUser().getUserId();

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setMobile(request.getMobile());
        user.setEmail(request.getEmail());
        user.setDeptId(request.getDeptId());
        user.setStatus(1);
        user.setRemark(request.getRemark());
        user.setTokenVersion(0);
        user.setCreateBy(operatorId);
        user.setUpdateBy(operatorId);
        userMapper.insert(user);
        saveUserRoles(user.getId(), roleIds, operatorId);
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserUpdateRequest request) {
        SysUser existing = getExistingUser(request.getId());
        validateDept(request.getDeptId());
        List<Long> roleIds = validateRoles(request.getRoleIds());
        Long operatorId = currentLoginUser().getUserId();

        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, existing.getId())
                .set(SysUser::getNickname, request.getNickname())
                .set(SysUser::getMobile, request.getMobile())
                .set(SysUser::getEmail, request.getEmail())
                .set(SysUser::getDeptId, request.getDeptId())
                .set(SysUser::getRemark, request.getRemark())
                .set(SysUser::getUpdateBy, operatorId));
        userRoleMapper.deleteByUserId(existing.getId());
        saveUserRoles(existing.getId(), roleIds, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysUser user = getExistingUser(id);
        if (id.equals(currentLoginUser().getUserId())) {
            throw new BusinessException("不能删除自己");
        }
        if (SUPER_ADMIN_USERNAME.equals(user.getUsername())) {
            throw new BusinessException("内置超级管理员不可删除");
        }
        userMapper.deleteById(id);
        userRoleMapper.deleteByUserId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, PasswordResetRequest request) {
        SysUser user = getExistingUser(id);
        int nextVersion = user.getTokenVersion() == null ? 1 : user.getTokenVersion() + 1;
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, id)
                .set(SysUser::getPassword, passwordEncoder.encode(request.getPassword()))
                .set(SysUser::getTokenVersion, nextVersion)
                .set(SysUser::getUpdateBy, currentLoginUser().getUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, StatusRequest request) {
        SysUser user = getExistingUser(id);
        Long operatorId = currentLoginUser().getUserId();
        if (Integer.valueOf(0).equals(request.getStatus())) {
            if (id.equals(operatorId)) {
                throw new BusinessException("不能停用自己");
            }
            if (SUPER_ADMIN_USERNAME.equals(user.getUsername())) {
                throw new BusinessException("内置超级管理员不可停用");
            }
        }
        LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, id)
                .set(SysUser::getStatus, request.getStatus())
                .set(SysUser::getUpdateBy, operatorId);
        if (Integer.valueOf(0).equals(request.getStatus())) {
            int nextVersion = user.getTokenVersion() == null ? 1 : user.getTokenVersion() + 1;
            wrapper.set(SysUser::getTokenVersion, nextVersion);
        }
        userMapper.update(null, wrapper);
    }

    @Override
    public List<DeptOptionVO> deptOptions() {
        return deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getStatus, 1)
                        .orderByAsc(SysDept::getSort)
                        .orderByAsc(SysDept::getId))
                .stream().map(dept -> {
                    DeptOptionVO vo = new DeptOptionVO();
                    vo.setId(dept.getId());
                    vo.setDeptName(dept.getDeptName());
                    return vo;
                }).toList();
    }

    @Override
    public List<RoleOptionVO> roleOptions() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getStatus, 1)
                        .orderByAsc(SysRole::getSort)
                        .orderByAsc(SysRole::getId))
                .stream().map(role -> {
                    RoleOptionVO vo = new RoleOptionVO();
                    vo.setId(role.getId());
                    vo.setRoleName(role.getRoleName());
                    vo.setRoleCode(role.getRoleCode());
                    return vo;
                }).toList();
    }

    /**
     * 查询存在且未删除的用户。
     *
     * @param id 用户ID
     * @return 用户
     */
    private SysUser getExistingUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return user;
    }

    /**
     * 校验部门存在且启用。
     *
     * @param deptId 部门ID
     */
    private void validateDept(Long deptId) {
        SysDept dept = deptMapper.selectById(deptId);
        if (dept == null) {
            throw new BusinessException("所属部门不存在");
        }
        if (!Integer.valueOf(1).equals(dept.getStatus())) {
            throw new BusinessException("所属部门已停用，请重新选择");
        }
    }

    /**
     * 校验角色均存在且启用，并去重。
     *
     * @param roleIds 角色ID列表
     * @return 去重后的角色ID列表
     */
    private List<Long> validateRoles(List<Long> roleIds) {
        List<Long> ids = roleIds.stream().distinct().toList();
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, ids)
                .eq(SysRole::getStatus, 1));
        if (roles.size() != ids.size()) {
            throw new BusinessException("角色不存在或已停用，请重新选择");
        }
        return ids;
    }

    /**
     * 保存用户角色绑定。
     *
     * @param userId     用户ID
     * @param roleIds    角色ID列表
     * @param operatorId 操作人ID
     */
    private void saveUserRoles(Long userId, List<Long> roleIds, Long operatorId) {
        for (Long roleId : roleIds) {
            SysUserRole relation = new SysUserRole();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            relation.setCreateBy(operatorId);
            relation.setUpdateBy(operatorId);
            userRoleMapper.insert(relation);
        }
    }

    /**
     * 批量构建用户列表视图。
     *
     * @param users 用户列表
     * @return 用户视图列表
     */
    private List<UserVO> buildUserVOList(List<SysUser> users) {
        if (users.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = users.stream().map(SysUser::getId).toList();
        Map<Long, List<SysRole>> userRoleMap = loadRolesByUserIds(userIds);
        Map<Long, SysDept> deptMap = loadDeptMap(users);
        boolean superAdmin = currentLoginUser().isSuperAdmin();
        List<UserVO> result = new ArrayList<>(users.size());
        for (SysUser user : users) {
            result.add(toUserVO(user, userRoleMap.getOrDefault(user.getId(), List.of()), deptMap, !superAdmin));
        }
        return result;
    }

    /**
     * 批量加载用户角色。
     *
     * @param userIds 用户ID列表
     * @return 用户ID到角色列表的映射
     */
    private Map<Long, List<SysRole>> loadRolesByUserIds(List<Long> userIds) {
        List<SysUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .in(SysUserRole::getUserId, userIds));
        if (relations.isEmpty()) {
            return Map.of();
        }
        List<Long> roleIds = relations.stream().map(SysUserRole::getRoleId).distinct().toList();
        Map<Long, SysRole> roleMap = new HashMap<>();
        roleMapper.selectList(new LambdaQueryWrapper<SysRole>().in(SysRole::getId, roleIds))
                .forEach(role -> roleMap.put(role.getId(), role));
        Map<Long, List<SysRole>> result = new HashMap<>();
        for (SysUserRole relation : relations) {
            SysRole role = roleMap.get(relation.getRoleId());
            if (role != null) {
                result.computeIfAbsent(relation.getUserId(), key -> new ArrayList<>()).add(role);
            }
        }
        return result;
    }

    /**
     * 批量加载用户所属部门。
     *
     * @param users 用户列表
     * @return 部门ID到部门的映射
     */
    private Map<Long, SysDept> loadDeptMap(List<SysUser> users) {
        List<Long> deptIds = users.stream()
                .map(SysUser::getDeptId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        if (deptIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, SysDept> result = new HashMap<>();
        deptMapper.selectList(new LambdaQueryWrapper<SysDept>().in(SysDept::getId, deptIds))
                .forEach(dept -> result.put(dept.getId(), dept));
        return result;
    }

    /**
     * 用户实体转视图对象。
     *
     * @param user       用户
     * @param roles      角色列表
     * @param deptMap    部门映射
     * @param maskMobile 是否脱敏手机号
     * @return 用户视图
     */
    private UserVO toUserVO(SysUser user, List<SysRole> roles, Map<Long, SysDept> deptMap,
                            boolean maskMobile) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setMobile(maskMobile ? maskMobile(user.getMobile()) : user.getMobile());
        vo.setEmail(user.getEmail());
        vo.setDeptId(user.getDeptId());
        SysDept dept = deptMap.get(user.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setRoles(roles.stream().map(role -> {
            UserVO.RoleInfo info = new UserVO.RoleInfo();
            info.setId(role.getId());
            info.setRoleName(role.getRoleName());
            info.setRoleCode(role.getRoleCode());
            return info;
        }).toList());
        vo.setStatus(user.getStatus());
        vo.setRemark(user.getRemark());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    /**
     * 手机号脱敏，保留前3位与后4位。
     *
     * @param mobile 手机号
     * @return 脱敏后的手机号
     */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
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
