package com.enterprise.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.admin.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 系统用户 Mapper。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 统计用户名占用数量（包含已逻辑删除数据，保证用户名不可复用）。
     *
     * @param username 用户名
     * @return 数量
     */
    @Select("SELECT COUNT(1) FROM sys_user WHERE username = #{username}")
    long countByUsernameIncludeDeleted(@Param("username") String username);
}
