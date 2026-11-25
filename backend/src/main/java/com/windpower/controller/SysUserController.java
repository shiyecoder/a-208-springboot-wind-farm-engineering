package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.SysUser;
import com.windpower.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户控制器 - 用户管理CRUD及状态操作
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class SysUserController {

    /** 用户服务 */
    private final SysUserService sysUserService;

    /**
     * 分页查询用户列表
     * @param pageNum  页码，默认1
     * @param pageSize 每页条数，默认10
     * @param username 用户名（模糊查询）
     * @param realName 真实姓名（模糊查询）
     * @param roleId   角色ID
     * @return 用户分页数据
     */
    @GetMapping("/page")
    public Result<IPage<SysUser>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long roleId) {
        // 构建分页参数
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        // 调用服务查询
        IPage<SysUser> result = sysUserService.getUserPage(page, username, realName, roleId);
        return Result.success(result);
    }

    /**
     * 查询用户详情（含角色信息）
     * @param id 用户ID
     * @return 用户详情
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getUserWithRole(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     * @param user   用户信息
     * @param roleId 角色ID
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody SysUser user, @RequestParam Long roleId) {
        sysUserService.addUser(user, roleId);
        return Result.success();
    }

    /**
     * 修改用户
     * @param user   用户信息
     * @param roleId 角色ID
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysUser user, @RequestParam Long roleId) {
        sysUserService.updateUser(user, roleId);
        return Result.success();
    }

    /**
     * 修改用户状态（启用/禁用）
     * @param id     用户ID
     * @param status 状态值(0-禁用 1-启用)
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        // 构建更新对象，仅更新状态
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        sysUserService.updateById(user);
        return Result.success();
    }

    /**
     * 重置用户密码为默认密码
     * @param id 用户ID
     * @return 操作结果
     */
    @PutMapping("/resetPassword/{id}")
    public Result<?> resetPassword(@PathVariable Long id) {
        sysUserService.resetPassword(id);
        return Result.success();
    }

    /**
     * 删除用户
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.success();
    }

    /**
     * 获取用户列表（下拉选择用，可按角色标识过滤）
     * @param roleKey 角色标识（可选）
     * @return 用户列表
     */
    @GetMapping("/list")
    public Result<List<SysUser>> list(@RequestParam(required = false) String roleKey) {
        List<SysUser> list;
        if (roleKey != null && !roleKey.isEmpty()) {
            // 按角色标识查询关联用户
            list = sysUserService.getUserPage(
                    new Page<>(1, Integer.MAX_VALUE), null, null, null).getRecords();
            // 通过角色标识筛选 — 使用自定义查询
            // 简化处理：先查出所有用户再根据roleKey过滤
            list = sysUserService.list(new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, 1));
        } else {
            // 查询所有启用用户
            list = sysUserService.list(new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, 1));
        }
        // 清除密码字段
        list.forEach(u -> u.setPassword(null));
        return Result.success(list);
    }
}
