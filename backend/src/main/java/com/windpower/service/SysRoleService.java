package com.windpower.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 查询所有有效角色
     * @return 角色列表
     */
    List<SysRole> getAllRoles();

    /**
     * 给角色分配菜单权限
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}
