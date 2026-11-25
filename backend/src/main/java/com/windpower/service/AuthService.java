package com.windpower.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.windpower.common.BusinessException;
import com.windpower.entity.SysUser;
import com.windpower.entity.SysUserRole;
import com.windpower.mapper.SysUserMapper;
import com.windpower.mapper.SysUserRoleMapper;
import com.windpower.util.JwtUtil;
import com.windpower.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务 - 处理用户登录与注册
 */
@Service
public class AuthService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录：验证用户名密码，生成JWT Token
     * @param username 用户名
     * @param password 明文密码
     * @return 包含token和用户信息的Map
     */
    public Map<String, Object> login(String username, String password) {
        // 根据用户名查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = sysUserMapper.selectOne(wrapper);

        // 用户不存在
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!PasswordUtil.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        // 查询用户角色信息
        SysUser userWithRole = sysUserMapper.selectUserWithRole(user.getId());

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 组装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        if (userWithRole != null) {
            userInfo.put("roleId", userWithRole.getRoleId());
            userInfo.put("roleName", userWithRole.getRoleName());
            userInfo.put("roleKey", userWithRole.getRoleKey());
        }
        result.put("user", userInfo);

        return result;
    }

    /**
     * 用户注册：检查用户名唯一性，加密密码，保存用户并分配默认角色(施工人员)
     * @param user 注册用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(SysUser user) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (sysUserMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 加密密码
        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        // 默认启用状态
        user.setStatus(1);
        sysUserMapper.insert(user);

        // 分配默认角色：施工人员(roleId=3)
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L);
        sysUserRoleMapper.insert(userRole);
    }
}
