package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.windpower.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 任务实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_task")
public class Task extends BaseEntity {

    /** 所属阶段ID */
    private Long stageId;

    /** 所属项目ID */
    private Long projectId;

    /** 任务名称 */
    private String taskName;

    /** 任务描述 */
    private String description;

    /** 负责人ID */
    private Long assigneeId;

    /** 计划开始日期 */
    private Date planStartDate;

    /** 计划结束日期 */
    private Date planEndDate;

    /** 实际开始日期 */
    private Date actualStartDate;

    /** 实际结束日期 */
    private Date actualEndDate;

    /** 优先级(0-低 1-中 2-高) */
    private Integer priority;

    /** 状态(0-待处理 1-进行中 2-已完成 3-已逾期) */
    private Integer status;

    /** 完成百分比(%) */
    private BigDecimal progress;

    /** 创建人 */
    private String createBy;

    /** 负责人姓名(非数据库字段) */
    @TableField(exist = false)
    private String assigneeName;

    /** 阶段名称(非数据库字段) */
    @TableField(exist = false)
    private String stageName;

    /** 项目名称(非数据库字段) */
    @TableField(exist = false)
    private String projectName;
}
