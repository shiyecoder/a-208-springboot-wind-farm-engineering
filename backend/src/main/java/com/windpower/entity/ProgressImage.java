package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 进度图片实体类
 */
@Data
@TableName("biz_progress_image")
public class ProgressImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 进度填报ID */
    private Long progressId;

    /** 图片路径 */
    private String imageUrl;

    /** 创建时间 */
    private Date createTime;
}
