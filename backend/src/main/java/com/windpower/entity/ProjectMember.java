package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 项目成员实体类
 */
@Data
@TableName("biz_project_member")
public class ProjectMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 用户ID */
    private Long userId;

    /** 成员角色 */
    private String role;

    /** 加入时间 */
    private Date joinTime;

    /** 用户姓名(非数据库字段) */
    @TableField(exist = false)
    private String realName;

    /** 用户名(非数据库字段) */
    @TableField(exist = false)
    private String username;

    /** 手机号(非数据库字段) */
    @TableField(exist = false)
    private String phone;
}
