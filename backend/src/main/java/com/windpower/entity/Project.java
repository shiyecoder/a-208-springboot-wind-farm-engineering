package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.windpower.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 项目实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_project")
public class Project extends BaseEntity {

    /** 项目名称 */
    private String projectName;

    /** 项目编号 */
    private String projectCode;

    /** 省 */
    private String province;

    /** 市 */
    private String city;

    /** 区 */
    private String district;

    /** 详细地址 */
    private String address;

    /** 装机容量(MW) */
    private BigDecimal capacity;

    /** 风机数量 */
    private Integer turbineCount;

    /** 计划开工日期 */
    private Date planStartDate;

    /** 计划竣工日期 */
    private Date planEndDate;

    /** 实际开工日期 */
    private Date actualStartDate;

    /** 实际竣工日期 */
    private Date actualEndDate;

    /** 项目负责人ID */
    private Long managerId;

    /** 项目描述 */
    private String description;

    /** 状态(0-未开工 1-施工中 2-已竣工 3-已验收) */
    private Integer status;

    /** 项目进度(%) */
    private BigDecimal progress;

    /** 创建人 */
    private String createBy;

    /** 项目经理姓名(非数据库字段) */
    @TableField(exist = false)
    private String managerName;
}
