package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父菜单ID(0表示顶级) */
    private Long parentId;

    /** 菜单名称 */
    private String menuName;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 图标名称 */
    private String icon;

    /** 排序号 */
    private Integer sortOrder;

    /** 菜单类型(0-目录 1-菜单 2-按钮) */
    private Integer menuType;

    /** 权限标识 */
    private String permission;

    /** 是否可见(0-隐藏 1-显示) */
    private Integer visible;

    /** 状态(0-禁用 1-启用) */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 子菜单列表(非数据库字段) */
    @TableField(exist = false)
    private List<SysMenu> children;
}
