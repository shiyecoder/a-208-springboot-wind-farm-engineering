package com.windpower.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.windpower.entity.*;
import com.windpower.mapper.*;
import com.windpower.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * 统计服务 - 提供仪表盘和各类统计数据
 */
@Service
public class StatsService {

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private IssueMapper issueMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ProgressMapper progressMapper;

    @Autowired
    private StageMapper stageMapper;

    /**
     * 获取仪表盘总览统计数据
     * @return 包含项目/任务/问题/用户/进度等各项计数
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        Long currentUserId = UserContext.getUserId();
        // 项目总数
        stats.put("projectCount", projectMapper.selectCount(null));
        // 任务总数
        stats.put("taskCount", taskMapper.selectCount(null));
        // 问题总数
        stats.put("issueCount", issueMapper.selectCount(null));
        // 用户总数
        stats.put("userCount", sysUserMapper.selectCount(null));
        // 进度填报总数
        stats.put("progressCount", progressMapper.selectCount(null));

        // 各状态项目数
        LambdaQueryWrapper<Project> ongoingW = new LambdaQueryWrapper<>();
        ongoingW.eq(Project::getStatus, 1);
        stats.put("ongoingCount", projectMapper.selectCount(ongoingW));

        LambdaQueryWrapper<Project> completedW = new LambdaQueryWrapper<>();
        completedW.in(Project::getStatus, 2, 3);
        stats.put("completedCount", projectMapper.selectCount(completedW));

        LambdaQueryWrapper<Project> notStartedW = new LambdaQueryWrapper<>();
        notStartedW.eq(Project::getStatus, 0);
        stats.put("notStartedCount", projectMapper.selectCount(notStartedW));

        // 逾期项目：计划结束日期已过，但状态仍为进行中
        LambdaQueryWrapper<Project> overdueW = new LambdaQueryWrapper<>();
        overdueW.eq(Project::getStatus, 1).lt(Project::getPlanEndDate, new Date());
        stats.put("overdueCount", projectMapper.selectCount(overdueW));

        // 待处理任务数
        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(Task::getStatus, 0);
        stats.put("pendingTaskCount", taskMapper.selectCount(taskWrapper));

        // 进行中的项目数
        stats.put("activeProjectCount", stats.get("ongoingCount"));

        // 待处理问题数
        LambdaQueryWrapper<Issue> issueWrapper = new LambdaQueryWrapper<>();
        issueWrapper.eq(Issue::getStatus, 0);
        stats.put("pendingIssueCount", issueMapper.selectCount(issueWrapper));

        // 待审批进度数
        LambdaQueryWrapper<Progress> progressWrapper = new LambdaQueryWrapper<>();
        progressWrapper.eq(Progress::getStatus, 0);
        long pendingCount = progressMapper.selectCount(progressWrapper);
        stats.put("pendingProgressCount", pendingCount);
        stats.put("pendingApproveCount", pendingCount);

        if (currentUserId != null) {
            // 当前项目经理负责的项目数量
            LambdaQueryWrapper<Project> managedProjectWrapper = new LambdaQueryWrapper<>();
            managedProjectWrapper.eq(Project::getManagerId, currentUserId);
            long managedProjectCount = projectMapper.selectCount(managedProjectWrapper);
            stats.put("managedProjectCount", managedProjectCount);

            // 当前项目经理近7天内到期的未完成任务数量
            List<Project> managedProjects = projectMapper.selectList(managedProjectWrapper);
            List<Long> managedProjectIds = managedProjects.stream().map(Project::getId).toList();
            if (!managedProjectIds.isEmpty()) {
                Calendar calendar = Calendar.getInstance();
                Date today = calendar.getTime();
                calendar.add(Calendar.DAY_OF_MONTH, 7);
                Date nextWeek = calendar.getTime();

                LambdaQueryWrapper<Task> dueSoonTaskWrapper = new LambdaQueryWrapper<>();
                dueSoonTaskWrapper.in(Task::getProjectId, managedProjectIds)
                        .in(Task::getStatus, Arrays.asList(0, 1))
                        .ge(Task::getPlanEndDate, today)
                        .le(Task::getPlanEndDate, nextWeek);
                stats.put("dueSoonTaskCount", taskMapper.selectCount(dueSoonTaskWrapper));
            } else {
                stats.put("dueSoonTaskCount", 0L);
            }

            // 当前施工人员待办/已完成任务统计
            LambdaQueryWrapper<Task> myTodoTaskWrapper = new LambdaQueryWrapper<>();
            myTodoTaskWrapper.eq(Task::getAssigneeId, currentUserId)
                    .in(Task::getStatus, Arrays.asList(0, 1, 3));
            stats.put("myTodoTaskCount", taskMapper.selectCount(myTodoTaskWrapper));

            LambdaQueryWrapper<Task> myCompletedTaskWrapper = new LambdaQueryWrapper<>();
            myCompletedTaskWrapper.eq(Task::getAssigneeId, currentUserId)
                    .eq(Task::getStatus, 2);
            stats.put("myCompletedTaskCount", taskMapper.selectCount(myCompletedTaskWrapper));

            // 今日需填报进度提醒：当前用户负责且今日尚未填报的进行中/待处理任务
            LambdaQueryWrapper<Task> activeTaskWrapper = new LambdaQueryWrapper<>();
            activeTaskWrapper.eq(Task::getAssigneeId, currentUserId)
                    .in(Task::getStatus, Arrays.asList(0, 1));
            List<Task> activeTasks = taskMapper.selectList(activeTaskWrapper);
            LocalDate todayLocalDate = LocalDate.now();
            Date todayStart = Date.from(todayLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date tomorrowStart = Date.from(todayLocalDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            long todayNeedReportCount = 0;
            for (Task task : activeTasks) {
                LambdaQueryWrapper<Progress> todayProgressWrapper = new LambdaQueryWrapper<>();
                todayProgressWrapper.eq(Progress::getTaskId, task.getId())
                        .eq(Progress::getReporterId, currentUserId)
                        .ge(Progress::getCreateTime, todayStart)
                        .lt(Progress::getCreateTime, tomorrowStart);
                if (progressMapper.selectCount(todayProgressWrapper) == 0) {
                    todayNeedReportCount++;
                }
            }
            stats.put("todayNeedReportCount", todayNeedReportCount);
        }

        return stats;
    }

    /**
     * 获取各项目进度统计
     * @return 每个项目的名称和当前进度
     */
    public List<Map<String, Object>> getProjectProgressStats() {
        List<Project> projects = projectMapper.selectList(null);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Project project : projects) {
            Map<String, Object> item = new HashMap<>();
            item.put("projectName", project.getProjectName());
            item.put("progress", project.getProgress());
            item.put("status", project.getStatus());
            result.add(item);
        }
        return result;
    }

    /**
     * 获取任务状态分布统计
     * @return 各状态任务数量
     */
    public List<Map<String, Object>> getTaskStatusStats() {
        // 任务状态：0-待处理 1-进行中 2-已完成 3-已逾期
        String[] statusNames = {"待处理", "进行中", "已完成", "已逾期"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < statusNames.length; i++) {
            LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Task::getStatus, i);
            Map<String, Object> item = new HashMap<>();
            item.put("name", statusNames[i]);
            item.put("value", taskMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取问题类型分布统计
     * @return 各类型问题数量
     */
    public List<Map<String, Object>> getIssueTypeStats() {
        // 问题类型：0-质量问题 1-安全隐患 2-设备故障 3-天气影响 4-其他
        String[] typeNames = {"质量问题", "安全隐患", "设备故障", "天气影响", "其他"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < typeNames.length; i++) {
            LambdaQueryWrapper<Issue> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Issue::getIssueType, i);
            Map<String, Object> item = new HashMap<>();
            item.put("name", typeNames[i]);
            item.put("value", issueMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取问题严重程度分布统计
     * @return 各严重程度问题数量
     */
    public List<Map<String, Object>> getIssueSeverityStats() {
        // 严重程度：0-轻微 1-一般 2-严重
        String[] severityNames = {"轻微", "一般", "严重"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < severityNames.length; i++) {
            LambdaQueryWrapper<Issue> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Issue::getSeverity, i);
            Map<String, Object> item = new HashMap<>();
            item.put("name", severityNames[i]);
            item.put("value", issueMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取月度进度填报统计（最近12个月）
     * @return 每月进度填报数量
     */
    public List<Map<String, Object>> getMonthlyProgressStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 11; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1);
            // 统计该月的进度填报数量
            LambdaQueryWrapper<Progress> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(Progress::getCreateTime, java.sql.Date.valueOf(monthStart))
                   .lt(Progress::getCreateTime, java.sql.Date.valueOf(monthEnd));
            Map<String, Object> item = new HashMap<>();
            item.put("month", monthStart.getYear() + "-" + String.format("%02d", monthStart.getMonthValue()));
            item.put("count", progressMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取施工人员任务统计
     * @return 每个施工人员负责的任务数量
     */
    public List<Map<String, Object>> getWorkerTaskStats() {
        // 查询所有有任务分配的用户
        List<SysUser> users = sysUserMapper.selectList(null);
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Task::getAssigneeId, user.getId());
            long taskCount = taskMapper.selectCount(wrapper);
            // 只统计有任务的用户
            if (taskCount > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("realName", user.getRealName());
                item.put("username", user.getUsername());
                item.put("taskCount", taskCount);
                // 统计已完成的任务数
                LambdaQueryWrapper<Task> doneWrapper = new LambdaQueryWrapper<>();
                doneWrapper.eq(Task::getAssigneeId, user.getId())
                           .eq(Task::getStatus, 2);
                item.put("completedCount", taskMapper.selectCount(doneWrapper));
                result.add(item);
            }
        }
        return result;
    }

    /**
     * 获取指定用户的任务状态分布统计
     * @param userId 用户ID
     * @return 该用户各状态任务数量
     */
    public List<Map<String, Object>> getMyTaskStatusStats(Long userId) {
        String[] statusNames = {"待处理", "进行中", "已完成", "已逾期"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < statusNames.length; i++) {
            LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Task::getAssigneeId, userId).eq(Task::getStatus, i);
            Map<String, Object> item = new HashMap<>();
            item.put("name", statusNames[i]);
            item.put("value", taskMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取指定用户的月度进度填报统计（最近12个月）
     * @param userId 用户ID
     * @return 该用户每月进度填报数量
     */
    public List<Map<String, Object>> getMyMonthlyProgressStats(Long userId) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 11; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1);
            LambdaQueryWrapper<Progress> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Progress::getReporterId, userId)
                   .ge(Progress::getCreateTime, java.sql.Date.valueOf(monthStart))
                   .lt(Progress::getCreateTime, java.sql.Date.valueOf(monthEnd));
            Map<String, Object> item = new HashMap<>();
            item.put("month", monthStart.getYear() + "-" + String.format("%02d", monthStart.getMonthValue()));
            item.put("count", progressMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }

    /**
     * 获取指定用户上报的问题类型分布统计
     * @param userId 用户ID
     * @return 该用户上报的各类型问题数量
     */
    public List<Map<String, Object>> getMyIssueTypeStats(Long userId) {
        String[] typeNames = {"质量问题", "安全隐患", "设备故障", "天气影响", "其他"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < typeNames.length; i++) {
            LambdaQueryWrapper<Issue> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Issue::getReporterId, userId).eq(Issue::getIssueType, i);
            Map<String, Object> item = new HashMap<>();
            item.put("name", typeNames[i]);
            item.put("value", issueMapper.selectCount(wrapper));
            result.add(item);
        }
        return result;
    }
}
