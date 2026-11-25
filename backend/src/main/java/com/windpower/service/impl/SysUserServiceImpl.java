package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.common.BusinessException;
import com.windpower.entity.SysUser;
import com.windpower.entity.SysUserRole;
import com.windpower.mapper.SysUserMapper;
import com.windpower.mapper.SysUserRoleMapper;
import com.windpower.service.SysUserService;
import com.windpower.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统用户服务实现类
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 分页查询用户列表(关联角色信息)
     */
    @Override
    public IPage<SysUser> getUserPage(Page<SysUser> page, String username, String realName, Long roleId) {
        return baseMapper.selectUserPage(page, username, realName, roleId);
    }

    /**
     * 查询用户详情(含角色信息)
     */
    @Override
    public SysUser getUserWithRole(Long userId) {
        return baseMapper.selectUserWithRole(userId);
    }

    /**
     * 新增用户：检查用户名唯一性，加密密码，保存用户及角色关联
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUser user, Long roleId) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }
        // 加密密码
        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        // 保存用户
        this.save(user);
        // 保存用户-角色关联
        if (roleId != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleId);
            sysUserRoleMapper.insert(userRole);
        }
    }

    /**
     * 修改用户信息，同步更新角色关联
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUser user, Long roleId) {
        // 更新用户基本信息
        this.updateById(user);
        // 更新用户-角色关联：先删除旧关联，再插入新关联
        if (roleId != null) {
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUserRole::getUserId, user.getId());
            sysUserRoleMapper.delete(wrapper);

            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleId);
            sysUserRoleMapper.insert(userRole);
        }
    }

    /**
     * 重置用户密码为默认密码 123456
     */
    @Override
    public void resetPassword(Long userId) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(PasswordUtil.encrypt("123456"));
        this.updateById(user);
    }
}
