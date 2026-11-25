package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.Task;
import com.windpower.service.NotificationService;
import com.windpower.service.TaskService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 任务控制器 - 任务管理及分配
 */
@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    /** 任务服务 */
    private final TaskService taskService;
    /** 通知服务 */
    private final NotificationService notificationService;

    /**
     * 分页查询任务列表（支持多条件筛选）
     * @param pageNum    页码，默认1
     * @param pageSize   每页条数，默认10
     * @param projectId  项目ID
     * @param stageId    阶段ID
     * @param status     任务状态
     * @param assigneeId 负责人ID
     * @param taskName   任务名称（模糊查询）
     * @return 任务分页数据
     */
    @GetMapping("/page")
    public Result<IPage<Task>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long stageId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String taskName) {
        // 构建分页参数
        Page<Task> page = new Page<>(pageNum, pageSize);
        // 调用服务层分页查询
        IPage<Task> result = taskService.getTaskPage(page, projectId, stageId, status, assigneeId, taskName);
        return Result.success(result);
    }

    /**
     * 查询当前登录用户的任务列表
     * @return 当前用户的任务分页数据
     */
    @GetMapping("/my")
    public Result<IPage<Task>> myTasks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 获取当前登录用户ID
        Long userId = UserContext.getUserId();
        Page<Task> page = new Page<>(pageNum, pageSize);
        // 查询分配给当前用户的任务
        IPage<Task> result = taskService.getTaskPage(page, null, null, null, userId, null);
        return Result.success(result);
    }

    /**
     * 查询任务详情
     * @param id 任务ID
     * @return 任务详情
     */
    @GetMapping("/{id}")
    public Result<Task> getById(@PathVariable Long id) {
        Task task = taskService.getById(id);
        return Result.success(task);
    }

    /**
     * 新增任务并通知负责人
     * @param task 任务信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody Task task) {
        // 设置创建人
        task.setCreateBy(UserContext.getUsername());
        taskService.save(task);
        // 向任务负责人发送通知
        if (task.getAssigneeId() != null) {
            notificationService.sendNotification(
                    task.getAssigneeId(),
                    "新任务分配",
                    "您有一个新任务：" + task.getTaskName(),
                    "task",
                    task.getId()
            );
        }
        return Result.success();
    }

    /**
     * 修改任务（含重新分配负责人时发送通知）
     * @param task 任务信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody Task task) {
        // 若更改了负责人，发送通知
        if (task.getAssigneeId() != null && task.getId() != null) {
            Task old = taskService.getById(task.getId());
            if (old != null && !task.getAssigneeId().equals(old.getAssigneeId())) {
                notificationService.sendNotification(
                        task.getAssigneeId(),
                        "任务重新分配",
                        "您有一个新分配的任务：" + (task.getTaskName() != null ? task.getTaskName() : old.getTaskName()),
                        "task",
                        task.getId()
                );
            }
        }
        taskService.updateById(task);
        return Result.success();
    }

    /**
     * 删除任务
     * @param id 任务ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        taskService.removeById(id);
        return Result.success();
    }
}
