package com.windpower.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.entity.SysUser;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 分页查询用户列表(关联角色信息)
     */
    IPage<SysUser> selectUserPage(Page<SysUser> page, @Param("username") String username,
                                   @Param("realName") String realName, @Param("roleId") Long roleId);

    /**
     * 根据用户ID查询用户详情(含角色)
     */
    SysUser selectUserWithRole(@Param("userId") Long userId);
}
