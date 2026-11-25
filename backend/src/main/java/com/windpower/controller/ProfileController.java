package com.windpower.controller;

import com.windpower.common.BusinessException;
import com.windpower.common.Result;
import com.windpower.entity.SysUser;
import com.windpower.mapper.SysUserMapper;
import com.windpower.service.SysUserService;
import com.windpower.util.PasswordUtil;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 个人中心控制器 - 个人信息管理及密码修改
 */
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    /** 用户服务 */
    private final SysUserService sysUserService;
    /** 用户Mapper */
    private final SysUserMapper sysUserMapper;

    /**
     * 获取当前登录用户的个人信息
     * @return 用户信息（排除密码）
     */
    @GetMapping("/info")
    public Result<SysUser> info() {
        // 从上下文获取当前用户ID
        Long userId = UserContext.getUserId();
        SysUser user = sysUserService.getUserWithRole(userId);
        if (user != null) {
            // 清空密码字段
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 修改当前用户个人信息（真实姓名、手机号、邮箱）
     * @param user 用户信息
     * @return 操作结果
     */
    @PutMapping("/info")
    public Result<?> updateInfo(@RequestBody SysUser user) {
        // 限定只能修改自己的信息
        Long userId = UserContext.getUserId();
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setRealName(user.getRealName());
        updateUser.setPhone(user.getPhone());
        updateUser.setEmail(user.getEmail());
        sysUserService.updateById(updateUser);
        return Result.success();
    }

    /**
     * 修改当前用户密码
     * @param params 包含oldPassword和newPassword
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        // 获取当前用户信息
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        // 验证旧密码是否正确
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        // 更新为新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(PasswordUtil.encrypt(newPassword));
        sysUserService.updateById(updateUser);
        return Result.success();
    }

    /**
     * 修改当前用户头像
     * @param params 包含avatar（头像URL）
     * @return 操作结果
     */
    @PutMapping("/avatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params) {
        String avatar = params.get("avatar");
        Long userId = UserContext.getUserId();
        // 仅更新头像字段
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setAvatar(avatar);
        sysUserService.updateById(updateUser);
        return Result.success();
    }
}
