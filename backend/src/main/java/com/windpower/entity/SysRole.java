package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.windpower.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统角色实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    /** 角色名称 */
    private String roleName;

    /** 角色标识 */
    private String roleKey;

    /** 角色描述 */
    private String description;

    /** 状态(0-禁用 1-启用) */
    private Integer status;

    /** 创建人 */
    private String createBy;
}
