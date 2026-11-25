package com.windpower.controller;

import com.windpower.common.Result;
import com.windpower.entity.SysMenu;
import com.windpower.service.SysMenuService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单控制器 - 菜单树管理
 */
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class SysMenuController {

    /** 菜单服务 */
    private final SysMenuService sysMenuService;

    /**
     * 获取完整菜单树（管理员用）
     * @return 树形菜单列表
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> tree = sysMenuService.getMenuTree();
        return Result.success(tree);
    }

    /**
     * 获取当前登录用户的菜单树（侧边栏渲染用）
     * @return 当前用户权限下的菜单树
     */
    @GetMapping("/user")
    public Result<List<SysMenu>> userMenus() {
        // 从上下文获取当前用户ID
        Long userId = UserContext.getUserId();
        List<SysMenu> tree = sysMenuService.getMenusByUserId(userId);
        return Result.success(tree);
    }

    /**
     * 查询菜单详情
     * @param id 菜单ID
     * @return 菜单详情
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getById(id);
        return Result.success(menu);
    }

    /**
     * 新增菜单
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success();
    }

    /**
     * 修改菜单
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysMenu menu) {
        sysMenuService.updateById(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysMenuService.removeById(id);
        return Result.success();
    }
}
