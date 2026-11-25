package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 施工阶段实体类
 */
@Data
@TableName("biz_stage")
public class Stage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属项目ID */
    private Long projectId;

    /** 阶段名称 */
    private String stageName;

    /** 阶段描述 */
    private String description;

    /** 计划开始日期 */
    private Date planStartDate;

    /** 计划结束日期 */
    private Date planEndDate;

    /** 实际开始日期 */
    private Date actualStartDate;

    /** 实际结束日期 */
    private Date actualEndDate;

    /** 权重占比(%) */
    private BigDecimal weight;

    /** 排序号 */
    private Integer sortOrder;

    /** 状态(0-未开始 1-进行中 2-已完成 3-已延期) */
    private Integer status;

    /** 阶段进度(%) */
    private BigDecimal progress;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer isDeleted;
}
