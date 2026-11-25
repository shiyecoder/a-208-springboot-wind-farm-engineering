package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 进度填报实体类
 */
@Data
@TableName("biz_progress")
public class Progress {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID */
    private Long taskId;

    /** 项目ID */
    private Long projectId;

    /** 阶段ID */
    private Long stageId;

    /** 填报人ID */
    private Long reporterId;

    /** 工作描述 */
    private String workDescription;

    /** 完成百分比(%) */
    private BigDecimal percentage;

    /** 填报日期 */
    private Date reportDate;

    /** 审批状态(0-待审批 1-已通过 2-已驳回) */
    private Integer status;

    /** 审批人ID */
    private Long approveBy;

    /** 审批时间 */
    private Date approveTime;

    /** 驳回原因 */
    private String rejectReason;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;

    /** 填报人姓名(非数据库字段) */
    @TableField(exist = false)
    private String reporterName;

    /** 审批人姓名(非数据库字段) */
    @TableField(exist = false)
    private String approverName;

    /** 任务名称(非数据库字段) */
    @TableField(exist = false)
    private String taskName;

    /** 项目名称(非数据库字段) */
    @TableField(exist = false)
    private String projectName;

    /** 阶段名称(非数据库字段) */
    @TableField(exist = false)
    private String stageName;

    /** 进度图片列表(非数据库字段) */
    @TableField(exist = false)
    private List<ProgressImage> images;
}
