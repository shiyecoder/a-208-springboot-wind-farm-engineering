package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.SysRole;
import com.windpower.entity.SysRoleMenu;
import com.windpower.mapper.SysRoleMenuMapper;
import com.windpower.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统角色控制器 - 角色管理及菜单权限分配
 */
@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class SysRoleController {

    /** 角色服务 */
    private final SysRoleService sysRoleService;
    /** 角色菜单关联Mapper */
    private final SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 分页查询角色列表
     * @param pageNum  页码，默认1
     * @param pageSize 每页条数，默认10
     * @param roleName 角色名称（模糊查询）
     * @return 角色分页数据
     */
    @GetMapping("/page")
    public Result<IPage<SysRole>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName) {
        // 构建分页和查询条件
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        // 按角色名称模糊查询
        if (roleName != null && !roleName.isEmpty()) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        wrapper.orderByAsc(SysRole::getId);
        IPage<SysRole> result = sysRoleService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 获取所有角色列表（下拉选择用）
     * @return 角色列表
     */
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        List<SysRole> list = sysRoleService.getAllRoles();
        return Result.success(list);
    }

    /**
     * 查询角色详情
     * @param id 角色ID
     * @return 角色详情
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success(role);
    }

    /**
     * 新增角色
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 修改角色
     * @param role 角色信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysRole role) {
        sysRoleService.updateById(role);
        return Result.success();
    }

    /**
     * 删除角色
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.success();
    }

    /**
     * 获取角色已分配的菜单ID列表
     * @param id 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        // 查询角色菜单关联表
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleMenu::getRoleId, id);
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(wrapper);
        // 提取菜单ID列表
        List<Long> menuIds = roleMenus.stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());
        return Result.success(menuIds);
    }

    /**
     * 给角色分配菜单权限
     * @param id      角色ID
     * @param menuIds 菜单ID列表
     * @return 操作结果
     */
    @PostMapping("/{id}/menus")
    public Result<?> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(id, menuIds);
        return Result.success();
    }
}
