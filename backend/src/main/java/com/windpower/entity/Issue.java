package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 问题记录实体类
 */
@Data
@TableName("biz_issue")
public class Issue {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 阶段ID */
    private Long stageId;

    /** 问题标题 */
    private String title;

    /** 问题描述 */
    private String description;

    /** 问题类型(0-质量问题 1-安全隐患 2-设备故障 3-天气影响 4-其他) */
    private Integer issueType;

    /** 严重程度(0-轻微 1-一般 2-严重) */
    private Integer severity;

    /** 上报人ID */
    private Long reporterId;

    /** 处理人ID */
    private Long handlerId;

    /** 处理方案 */
    private String solution;

    /** 状态(0-待处理 1-处理中 2-已解决 3-已关闭) */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;

    /** 上报人姓名(非数据库字段) */
    @TableField(exist = false)
    private String reporterName;

    /** 处理人姓名(非数据库字段) */
    @TableField(exist = false)
    private String handlerName;

    /** 项目名称(非数据库字段) */
    @TableField(exist = false)
    private String projectName;

    /** 阶段名称(非数据库字段) */
    @TableField(exist = false)
    private String stageName;

    /** 问题图片列表(非数据库字段) */
    @TableField(exist = false)
    private List<IssueImage> images;
}
