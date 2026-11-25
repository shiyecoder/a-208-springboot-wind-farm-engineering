package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 问题图片实体类
 */
@Data
@TableName("biz_issue_image")
public class IssueImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 问题ID */
    private Long issueId;

    /** 图片路径 */
    private String imageUrl;

    /** 创建时间 */
    private Date createTime;
}
