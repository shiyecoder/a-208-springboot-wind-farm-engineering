package com.windpower.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /**
     * 获取完整菜单树结构
     * @return 树形菜单列表
     */
    List<SysMenu> getMenuTree();

    /**
     * 根据用户ID获取菜单树
     * @param userId 用户ID
     * @return 树形菜单列表
     */
    List<SysMenu> getMenusByUserId(Long userId);

    /**
     * 根据角色ID获取菜单列表
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<SysMenu> getMenusByRoleId(Long roleId);
}
