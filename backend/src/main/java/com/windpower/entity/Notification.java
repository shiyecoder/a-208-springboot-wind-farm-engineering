package com.windpower.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 通知实体类
 */
@Data
@TableName("biz_notification")
public class Notification {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 接收用户ID */
    private Long userId;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 通知类型(task-任务 progress-进度 issue-问题) */
    private String type;

    /** 关联业务ID */
    private Long relatedId;

    /** 是否已读(0-未读 1-已读) */
    private Integer isRead;

    /** 创建时间 */
    private Date createTime;
}
