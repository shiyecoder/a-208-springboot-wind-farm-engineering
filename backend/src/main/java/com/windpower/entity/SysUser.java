package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.windpower.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /** 用户名 */
    private String username;

    /** 密码(SHA-256加密) */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像路径 */
    private String avatar;

    /** 状态(0-禁用 1-启用) */
    private Integer status;

    /** 创建人 */
    private String createBy;

    /** 角色ID(非数据库字段，用于查询结果) */
    @TableField(exist = false)
    private Long roleId;

    /** 角色名称(非数据库字段) */
    @TableField(exist = false)
    private String roleName;

    /** 角色标识(非数据库字段) */
    @TableField(exist = false)
    private String roleKey;
}
