package com.windpower.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.SysUser;

/**
 * 系统用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 分页查询用户列表
     * @param page     分页参数
     * @param username 用户名(模糊查询)
     * @param realName 真实姓名(模糊查询)
     * @param roleId   角色ID
     * @return 用户分页数据
     */
    IPage<SysUser> getUserPage(Page<SysUser> page, String username, String realName, Long roleId);

    /**
     * 查询用户详情(含角色信息)
     * @param userId 用户ID
     * @return 用户信息
     */
    SysUser getUserWithRole(Long userId);

    /**
     * 新增用户
     * @param user   用户信息
     * @param roleId 角色ID
     */
    void addUser(SysUser user, Long roleId);

    /**
     * 修改用户信息
     * @param user   用户信息
     * @param roleId 角色ID
     */
    void updateUser(SysUser user, Long roleId);

    /**
     * 重置用户密码为默认密码(123456)
     * @param userId 用户ID
     */
    void resetPassword(Long userId);
}
