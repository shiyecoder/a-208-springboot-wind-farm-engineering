package com.windpower.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.Project;
import com.windpower.entity.Progress;
import com.windpower.service.NotificationService;
import com.windpower.service.ProjectService;
import com.windpower.service.ProgressService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 进度填报控制器 - 进度提交与审批
 */
@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    /** 进度服务 */
    private final ProgressService progressService;
    /** 通知服务 */
    private final NotificationService notificationService;
    /** 项目服务 */
    private final ProjectService projectService;

    /**
     * 分页查询进度填报列表
     * @param pageNum    页码，默认1
     * @param pageSize   每页条数，默认10
     * @param projectId  项目ID
     * @param status     审批状态
     * @param reporterId 填报人ID
     * @return 进度分页数据
     */
    @GetMapping("/page")
    public Result<IPage<Progress>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long reporterId) {
        // 构建分页参数
        Page<Progress> page = new Page<>(pageNum, pageSize);
        // 调用服务层查询
        IPage<Progress> result = progressService.getProgressPage(page, projectId, status, reporterId);
        return Result.success(result);
    }

    /**
     * 查询当前登录用户的进度填报记录
     * @return 当前用户的进度分页数据
     */
    @GetMapping("/my")
    public Result<IPage<Progress>> myProgress(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status) {
        // 获取当前登录用户ID
        Long userId = UserContext.getUserId();
        Page<Progress> page = new Page<>(pageNum, pageSize);
        // 按填报人查询
        IPage<Progress> result = progressService.getProgressPage(page, projectId, status, userId);
        return Result.success(result);
    }

    /**
     * 提交进度填报（含图片）
     * @param params 包含进度信息和图片URL列表
     * @return 操作结果
     */
    @PostMapping
    public Result<?> submit(@RequestBody Map<String, Object> params) {
        Long reporterId = UserContext.getUserId();
        // 解析进度基本信息
        Progress progress = new Progress();
        if (params.get("taskId") != null) {
            progress.setTaskId(Long.valueOf(params.get("taskId").toString()));
        }
        if (params.get("projectId") != null) {
            progress.setProjectId(Long.valueOf(params.get("projectId").toString()));
        }
        if (params.get("stageId") != null) {
            progress.setStageId(Long.valueOf(params.get("stageId").toString()));
        }
        progress.setWorkDescription((String) params.get("workDescription"));
        if (params.get("percentage") != null) {
            progress.setPercentage(new java.math.BigDecimal(params.get("percentage").toString()));
        }
        // 设置填报人为当前登录用户
        progress.setReporterId(reporterId);
        progress.setStatus(0); // 待审批

        // 提取图片URL列表
        List<String> imageUrls = (List<String>) params.get("imageUrls");
        // 调用服务层提交进度
        progressService.submitProgress(progress, imageUrls);

        if (progress.getProjectId() != null) {
            Project project = projectService.getById(progress.getProjectId());
            if (project != null && project.getManagerId() != null && !project.getManagerId().equals(reporterId)) {
                notificationService.sendNotification(
                        project.getManagerId(),
                        "进度待审批",
                        "项目【" + project.getProjectName() + "】有新的进度填报待您审批",
                        "progress",
                        progress.getId()
                );
            }
        }
        return Result.success();
    }

    /**
     * 审批进度填报（通过/驳回）
     * @param id           进度ID
     * @param status       审批状态(1-通过 2-驳回)
     * @param rejectReason 驳回原因（驳回时必填）
     * @return 操作结果
     */
    @PutMapping("/approve")
    public Result<?> approve(@RequestParam Long id,
                             @RequestParam Integer status,
                             @RequestParam(required = false) String rejectReason) {
        // 获取当前审批人ID
        Long approveBy = UserContext.getUserId();
        // 调用服务层审批
        progressService.approve(id, status, rejectReason, approveBy);
        // 查询进度记录，向填报人发送审批通知
        Progress progress = progressService.getById(id);
        if (progress != null && progress.getReporterId() != null) {
            String title = status == 1 ? "进度审批通过" : "进度审批驳回";
            String content = status == 1 ? "您提交的进度填报已通过审批" : "您提交的进度填报被驳回，原因：" + rejectReason;
            notificationService.sendNotification(
                    progress.getReporterId(),
                    title,
                    content,
                    "progress",
                    id
            );
        }
        return Result.success();
    }
}
