package com.enterprise.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.admin.entity.SysUserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户角色关联 Mapper。
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 物理删除用户的所有角色绑定，避免逻辑删除与唯一索引冲突。
     *
     * @param userId 用户ID
     * @return 删除行数
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 统计绑定到指定角色的用户数量。
     *
     * @param roleId 角色ID
     * @return 用户数量
     */
    @Select("SELECT COUNT(1) FROM sys_user_role WHERE role_id = #{roleId} AND deleted = 0")
    long countByRoleId(@Param("roleId") Long roleId);
}
