package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.entity.SysMenu;
import com.windpower.mapper.SysMenuMapper;
import com.windpower.service.SysMenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现类
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    /**
     * 获取完整菜单树：查询所有菜单并构建树形结构
     */
    @Override
    public List<SysMenu> getMenuTree() {
        // 查询所有菜单，按排序号升序
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysMenu::getSortOrder);
        List<SysMenu> allMenus = this.list(wrapper);
        // 构建树形结构
        return buildTree(allMenus);
    }

    /**
     * 根据用户ID获取菜单树（通过用户->角色->菜单层级关联查询）
     */
    @Override
    public List<SysMenu> getMenusByUserId(Long userId) {
        List<SysMenu> menus = baseMapper.selectMenusByUserId(userId);
        List<SysMenu> visibleMenus = menus.stream()
                .filter(menu -> Integer.valueOf(1).equals(menu.getStatus()))
                .filter(menu -> !Integer.valueOf(0).equals(menu.getVisible()))
                .collect(Collectors.toList());
        return buildTree(visibleMenus);
    }

    /**
     * 根据角色ID获取菜单列表
     */
    @Override
    public List<SysMenu> getMenusByRoleId(Long roleId) {
        return baseMapper.selectMenusByRoleId(roleId);
    }

    /**
     * 构建菜单树：parentId=0为根节点，递归匹配子节点
     * @param allMenus 所有菜单列表
     * @return 树形菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        // 筛选出根节点（parentId为0或null）
        List<SysMenu> rootMenus = allMenus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0)
                .collect(Collectors.toList());
        // 递归设置子节点
        for (SysMenu root : rootMenus) {
            root.setChildren(getChildren(root.getId(), allMenus));
        }
        return rootMenus;
    }

    /**
     * 递归获取子菜单
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .collect(Collectors.toList());
        // 递归查找每个子节点的下级节点
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}
