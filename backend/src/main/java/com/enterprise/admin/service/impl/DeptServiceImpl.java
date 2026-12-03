package com.enterprise.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.enterprise.admin.common.exception.BusinessException;
import com.enterprise.admin.common.result.ResultCode;
import com.enterprise.admin.dto.query.DeptQuery;
import com.enterprise.admin.dto.request.DeptCreateRequest;
import com.enterprise.admin.dto.request.DeptUpdateRequest;
import com.enterprise.admin.dto.request.StatusRequest;
import com.enterprise.admin.dto.response.DeptVO;
import com.enterprise.admin.entity.SysDept;
import com.enterprise.admin.entity.SysUser;
import com.enterprise.admin.mapper.SysDeptMapper;
import com.enterprise.admin.mapper.SysUserMapper;
import com.enterprise.admin.security.LoginUser;
import com.enterprise.admin.service.DeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统部门服务实现。
 */
@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements DeptService {

    /** 顶级公司部门ID */
    private static final long ROOT_DEPT_ID = 1L;

    /** 部门最大层级 */
    private static final int MAX_DEPTH = 5;

    private final SysDeptMapper deptMapper;

    private final SysUserMapper userMapper;

    @Override
    public List<DeptVO> tree(DeptQuery query) {
        List<SysDept> depts = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .like(StringUtils.hasText(query.getDeptName()), SysDept::getDeptName, query.getDeptName())
                .eq(query.getStatus() != null, SysDept::getStatus, query.getStatus())
                .orderByAsc(SysDept::getSort)
                .orderByAsc(SysDept::getId));
        return buildTree(depts);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DeptCreateRequest request) {
        long parentId = normalizeParentId(request.getParentId());
        if (parentId == 0) {
            throw new BusinessException("顶级部门只能有一个，请选择上级部门");
        }
        SysDept parent = validateParent(parentId, null);
        validateNameUnique(parentId, request.getDeptName(), null);
        Long operatorId = currentLoginUser().getUserId();
        SysDept dept = new SysDept();
        dept.setParentId(parentId);
        dept.setDeptName(request.getDeptName());
        dept.setAncestors(buildAncestors(parentId, parent));
        dept.setLeader(request.getLeader());
        dept.setPhone(request.getPhone());
        dept.setSort(request.getSort());
        dept.setStatus(request.getStatus());
        dept.setCreateBy(operatorId);
        dept.setUpdateBy(operatorId);
        deptMapper.insert(dept);
        return dept.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DeptUpdateRequest request) {
        SysDept existing = getExistingDept(request.getId());
        long parentId = normalizeParentId(request.getParentId());
        if (existing.getId() == ROOT_DEPT_ID && parentId != 0) {
            throw new BusinessException("顶级部门不可调整上级");
        }
        if (existing.getId() != ROOT_DEPT_ID && parentId == 0) {
            throw new BusinessException("顶级部门只能有一个，请选择上级部门");
        }
        SysDept parent = validateParent(parentId, existing.getId());
        validateNameUnique(parentId, request.getDeptName(), existing.getId());
        String newAncestors = buildAncestors(parentId, parent);
        long oldParentId = existing.getParentId() == null ? 0L : existing.getParentId();

        deptMapper.update(null, new LambdaUpdateWrapper<SysDept>()
                .eq(SysDept::getId, existing.getId())
                .set(SysDept::getParentId, parentId)
                .set(SysDept::getDeptName, request.getDeptName())
                .set(SysDept::getAncestors, newAncestors)
                .set(SysDept::getLeader, request.getLeader())
                .set(SysDept::getPhone, request.getPhone())
                .set(SysDept::getSort, request.getSort())
                .set(SysDept::getStatus, request.getStatus())
                .set(SysDept::getUpdateBy, currentLoginUser().getUserId()));

        if (oldParentId != parentId) {
            updateDescendantAncestors(existing, newAncestors);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getExistingDept(id);
        if (id == ROOT_DEPT_ID) {
            throw new BusinessException("顶级部门不可删除");
        }
        if (deptMapper.selectCount(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, id)) > 0) {
            throw new BusinessException(ResultCode.RELATED_DATA_EXISTS.getCode(), "存在下级部门，无法删除");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeptId, id)) > 0) {
            throw new BusinessException(ResultCode.RELATED_DATA_EXISTS.getCode(), "该部门下存在用户，无法删除");
        }
        deptMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, StatusRequest request) {
        getExistingDept(id);
        deptMapper.update(null, new LambdaUpdateWrapper<SysDept>()
                .eq(SysDept::getId, id)
                .set(SysDept::getStatus, request.getStatus())
                .set(SysDept::getUpdateBy, currentLoginUser().getUserId()));
    }

    /**
     * 校验上级部门。
     *
     * @param parentId 上级部门ID，0 表示顶级
     * @param selfId   当前部门ID，新增时为 null
     * @return 上级部门实体，顶级返回 null
     */
    private SysDept validateParent(long parentId, Long selfId) {
        if (parentId == 0) {
            return null;
        }
        if (selfId != null && parentId == selfId) {
            throw new BusinessException("上级部门不能选择自己");
        }
        SysDept parent = deptMapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException("上级部门不存在");
        }
        if (selfId != null && containsAncestorId(parent.getAncestors(), selfId)) {
            throw new BusinessException("上级部门不能选择自己的下级");
        }
        if (countAncestors(parent.getAncestors()) + 2 > MAX_DEPTH) {
            throw new BusinessException("部门层级最多支持5级");
        }
        return parent;
    }

    /**
     * 校验同层级部门名称唯一。
     *
     * @param parentId 上级部门ID
     * @param deptName 部门名称
     * @param excludeId 排除的部门ID
     */
    private void validateNameUnique(long parentId, String deptName, Long excludeId) {
        long count = deptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, parentId)
                .eq(SysDept::getDeptName, deptName)
                .ne(excludeId != null, SysDept::getId, excludeId));
        if (count > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "同层级下部门名称已存在");
        }
    }

    /**
     * 构建祖级路径。
     *
     * @param parentId 上级部门ID
     * @param parent   上级部门
     * @return 祖级路径
     */
    private String buildAncestors(long parentId, SysDept parent) {
        if (parentId == 0 || parent == null) {
            return "0";
        }
        return parent.getAncestors() + "," + parentId;
    }

    /**
     * 部门变更上级后同步更新所有下级部门的祖级路径。
     *
     * @param existing     原部门
     * @param newAncestors 新的祖级路径
     */
    private void updateDescendantAncestors(SysDept existing, String newAncestors) {
        String oldPrefix = existing.getAncestors() + "," + existing.getId();
        List<SysDept> descendants = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .likeRight(SysDept::getAncestors, oldPrefix));
        for (SysDept descendant : descendants) {
            String ancestors = newAncestors + descendant.getAncestors().substring(oldPrefix.length());
            deptMapper.update(null, new LambdaUpdateWrapper<SysDept>()
                    .eq(SysDept::getId, descendant.getId())
                    .set(SysDept::getAncestors, ancestors));
        }
    }

    /**
     * 判断祖级路径中是否包含指定部门ID。
     *
     * @param ancestors 祖级路径
     * @param id        部门ID
     * @return 是否包含
     */
    private boolean containsAncestorId(String ancestors, Long id) {
        if (!StringUtils.hasText(ancestors)) {
            return false;
        }
        for (String item : ancestors.split(",")) {
            if (String.valueOf(id).equals(item.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 统计祖级路径层级（不含 0）。
     *
     * @param ancestors 祖级路径
     * @return 层级数
     */
    private int countAncestors(String ancestors) {
        if (!StringUtils.hasText(ancestors)) {
            return 0;
        }
        int count = 0;
        for (String item : ancestors.split(",")) {
            if (StringUtils.hasText(item) && !"0".equals(item.trim())) {
                count++;
            }
        }
        return count;
    }

    /**
     * 查询存在且未删除的部门。
     *
     * @param id 部门ID
     * @return 部门
     */
    private SysDept getExistingDept(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return dept;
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
     * 构建部门树。
     *
     * @param depts 部门列表
     * @return 部门树
     */
    private List<DeptVO> buildTree(List<SysDept> depts) {
        List<DeptVO> nodes = depts.stream().map(this::toVO).toList();
        Map<Long, DeptVO> nodeMap = nodes.stream()
                .collect(Collectors.toMap(DeptVO::getId, Function.identity()));
        List<DeptVO> roots = new ArrayList<>();
        for (DeptVO node : nodes) {
            DeptVO parent = node.getParentId() == null ? null : nodeMap.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    /**
     * 部门实体转视图对象。
     *
     * @param dept 部门实体
     * @return 部门视图
     */
    private DeptVO toVO(SysDept dept) {
        DeptVO vo = new DeptVO();
        vo.setId(dept.getId());
        vo.setParentId(dept.getParentId());
        vo.setDeptName(dept.getDeptName());
        vo.setAncestors(dept.getAncestors());
        vo.setLeader(dept.getLeader());
        vo.setPhone(dept.getPhone());
        vo.setSort(dept.getSort());
        vo.setStatus(dept.getStatus());
        vo.setCreateTime(dept.getCreateTime());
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
