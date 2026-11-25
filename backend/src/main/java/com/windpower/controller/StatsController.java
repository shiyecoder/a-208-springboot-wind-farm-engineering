package com.windpower.controller;

import com.windpower.common.Result;
import com.windpower.service.StatsService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计控制器 - 仪表盘和各类统计数据接口
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    /** 统计服务 */
    private final StatsService statsService;

    /**
     * 获取仪表盘总览统计数据
     * @return 各项统计计数
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> stats = statsService.getDashboardStats();
        return Result.success(stats);
    }

    /**
     * 获取各项目进度统计
     * @return 项目名称及进度列表
     */
    @GetMapping("/projectProgress")
    public Result<List<Map<String, Object>>> projectProgress() {
        List<Map<String, Object>> data = statsService.getProjectProgressStats();
        return Result.success(data);
    }

    /**
     * 获取任务状态分布统计
     * @return 各状态任务数量
     */
    @GetMapping("/taskStatus")
    public Result<List<Map<String, Object>>> taskStatus() {
        List<Map<String, Object>> data = statsService.getTaskStatusStats();
        return Result.success(data);
    }

    /**
     * 获取问题类型分布统计
     * @return 各类型问题数量
     */
    @GetMapping("/issueType")
    public Result<List<Map<String, Object>>> issueType() {
        List<Map<String, Object>> data = statsService.getIssueTypeStats();
        return Result.success(data);
    }

    /**
     * 获取问题严重程度分布统计
     * @return 各严重程度问题数量
     */
    @GetMapping("/issueSeverity")
    public Result<List<Map<String, Object>>> issueSeverity() {
        List<Map<String, Object>> data = statsService.getIssueSeverityStats();
        return Result.success(data);
    }

    /**
     * 获取月度进度填报统计（最近12个月）
     * @return 每月进度填报数量
     */
    @GetMapping("/monthlyProgress")
    public Result<List<Map<String, Object>>> monthlyProgress() {
        List<Map<String, Object>> data = statsService.getMonthlyProgressStats();
        return Result.success(data);
    }

    /**
     * 获取施工人员任务统计
     * @return 每个施工人员的任务数量
     */
    @GetMapping("/workerTask")
    public Result<List<Map<String, Object>>> workerTask() {
        List<Map<String, Object>> data = statsService.getWorkerTaskStats();
        return Result.success(data);
    }

    /**
     * 获取当前用户的任务状态分布统计
     * @return 当前用户各状态任务数量
     */
    @GetMapping("/myTaskStatus")
    public Result<List<Map<String, Object>>> myTaskStatus() {
        Long userId = UserContext.getUserId();
        List<Map<String, Object>> data = statsService.getMyTaskStatusStats(userId);
        return Result.success(data);
    }

    /**
     * 获取当前用户的月度进度填报统计（最近12个月）
     * @return 当前用户每月进度填报数量
     */
    @GetMapping("/myMonthlyProgress")
    public Result<List<Map<String, Object>>> myMonthlyProgress() {
        Long userId = UserContext.getUserId();
        List<Map<String, Object>> data = statsService.getMyMonthlyProgressStats(userId);
        return Result.success(data);
    }

    /**
     * 获取当前用户的问题类型分布统计
     * @return 当前用户上报的各类型问题数量
     */
    @GetMapping("/myIssueType")
    public Result<List<Map<String, Object>>> myIssueType() {
        Long userId = UserContext.getUserId();
        List<Map<String, Object>> data = statsService.getMyIssueTypeStats(userId);
        return Result.success(data);
    }
}
