package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.Notification;
import com.windpower.mapper.NotificationMapper;
import com.windpower.service.NotificationService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通知控制器 - 消息通知管理
 */
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    /** 通知服务 */
    private final NotificationService notificationService;
    /** 通知Mapper */
    private final NotificationMapper notificationMapper;

    /**
     * 分页查询当前用户的通知列表（按时间倒序）
     * @param pageNum  页码，默认1
     * @param pageSize 每页条数，默认10
     * @return 通知分页数据
     */
    @GetMapping("/page")
    public Result<IPage<Notification>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 获取当前登录用户ID
        Long userId = UserContext.getUserId();
        // 构建分页和查询条件
        Page<Notification> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        // 只查询当前用户的通知
        wrapper.eq(Notification::getUserId, userId);
        // 按创建时间倒序排列
        wrapper.orderByDesc(Notification::getCreateTime);
        IPage<Notification> result = notificationMapper.selectPage(page, wrapper);
        return Result.success(result);
    }

    /**
     * 获取当前用户未读通知数量
     * @return 未读数量
     */
    @GetMapping("/unread")
    public Result<Integer> unreadCount() {
        Long userId = UserContext.getUserId();
        int count = notificationService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 将指定通知标记为已读
     * @param id 通知ID
     * @return 操作结果
     */
    @PutMapping("/read/{id}")
    public Result<?> markRead(@PathVariable Long id) {
        // 更新通知已读状态
        Notification notification = new Notification();
        notification.setId(id);
        notification.setIsRead(1);
        notificationMapper.updateById(notification);
        return Result.success();
    }

    /**
     * 将当前用户所有通知标记为已读
     * @return 操作结果
     */
    @PutMapping("/readAll")
    public Result<?> markAllRead() {
        Long userId = UserContext.getUserId();
        notificationService.markAllRead(userId);
        return Result.success();
    }
}
