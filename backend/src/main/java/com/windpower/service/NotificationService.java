package com.windpower.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.Notification;

/**
 * 通知服务接口
 */
public interface NotificationService extends IService<Notification> {

    /**
     * 发送通知给指定用户
     * @param userId    接收用户ID
     * @param title     通知标题
     * @param content   通知内容
     * @param type      通知类型(task/progress/issue)
     * @param relatedId 关联业务ID
     */
    void sendNotification(Long userId, String title, String content, String type, Long relatedId);

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读数量
     */
    int getUnreadCount(Long userId);

    /**
     * 将用户所有未读通知标记为已读
     * @param userId 用户ID
     */
    void markAllRead(Long userId);
}
