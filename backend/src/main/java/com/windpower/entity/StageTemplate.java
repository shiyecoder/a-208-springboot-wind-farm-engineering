package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 阶段模板实体类
 */
@Data
@TableName("biz_stage_template")
public class StageTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 阶段名称 */
    private String stageName;

    /** 阶段描述 */
    private String description;

    /** 排序号 */
    private Integer sortOrder;
}
