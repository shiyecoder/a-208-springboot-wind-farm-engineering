package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.Issue;
import com.windpower.entity.IssueImage;
import com.windpower.entity.Project;
import com.windpower.entity.Stage;
import com.windpower.entity.SysUser;
import com.windpower.mapper.IssueImageMapper;
import com.windpower.service.IssueService;
import com.windpower.service.NotificationService;
import com.windpower.service.ProjectService;
import com.windpower.service.StageService;
import com.windpower.service.SysUserService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 问题记录控制器 - 问题上报、处理及查询
 */
@RestController
@RequestMapping("/api/issue")
@RequiredArgsConstructor
public class IssueController {

    /** 问题服务 */
    private final IssueService issueService;
    /** 问题图片Mapper */
    private final IssueImageMapper issueImageMapper;
    /** 通知服务 */
    private final NotificationService notificationService;
    /** 项目服务（用于查询项目负责人） */
    private final ProjectService projectService;
    /** 阶段服务 */
    private final StageService stageService;
    /** 用户服务 */
    private final SysUserService sysUserService;

    /**
     * 分页查询问题列表（支持多条件筛选）
     * @param pageNum   页码，默认1
     * @param pageSize  每页条数，默认10
     * @param projectId 项目ID
     * @param issueType 问题类型
     * @param severity  严重程度
     * @param status    处理状态
     * @return 问题分页数据
     */
    @GetMapping("/page")
    public Result<IPage<Issue>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer issueType,
            @RequestParam(required = false) Integer severity,
            @RequestParam(required = false) Integer status) {
        // 构建分页参数
        Page<Issue> page = new Page<>(pageNum, pageSize);
        // 调用服务层查询
        IPage<Issue> result = issueService.getIssuePage(page, projectId, issueType, severity, status);
        return Result.success(result);
    }

    /**
     * 查询当前登录用户上报的问题列表
     * @param pageNum   页码，默认1
     * @param pageSize  每页条数，默认10
     * @param issueType 问题类型
     * @param severity  严重程度
     * @param status    处理状态
     * @return 当前用户上报的问题分页数据
     */
    @GetMapping("/my")
    public Result<IPage<Issue>> myIssues(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer issueType,
            @RequestParam(required = false) Integer severity,
            @RequestParam(required = false) Integer status) {
        Long userId = UserContext.getUserId();
        Page<Issue> page = new Page<>(pageNum, pageSize);
        IPage<Issue> result = issueService.getMyIssuePage(page, userId, projectId, issueType, severity, status);
        return Result.success(result);
    }

    /**
     * 查询问题详情（含图片列表）
     * @param id 问题ID
     * @return 问题详情
     */
    @GetMapping("/{id}")
    public Result<Issue> getById(@PathVariable Long id) {
        // 查询问题基本信息
        Issue issue = issueService.getById(id);
        if (issue != null) {
            if (issue.getProjectId() != null) {
                Project project = projectService.getById(issue.getProjectId());
                if (project != null) {
                    issue.setProjectName(project.getProjectName());
                }
            }

            if (issue.getStageId() != null) {
                Stage stage = stageService.getById(issue.getStageId());
                if (stage != null) {
                    issue.setStageName(stage.getStageName());
                }
            }

            if (issue.getReporterId() != null) {
                SysUser reporter = sysUserService.getById(issue.getReporterId());
                if (reporter != null) {
                    issue.setReporterName(reporter.getRealName());
                }
            }

            if (issue.getHandlerId() != null) {
                SysUser handler = sysUserService.getById(issue.getHandlerId());
                if (handler != null) {
                    issue.setHandlerName(handler.getRealName());
                }
            }

            // 查询关联的图片列表
            LambdaQueryWrapper<IssueImage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(IssueImage::getIssueId, id);
            List<IssueImage> images = issueImageMapper.selectList(wrapper);
            issue.setImages(images);
        }
        return Result.success(issue);
    }

    /**
     * 新增问题（含图片，并通知项目负责人）
     * @param params 包含问题信息和图片URL列表
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody Map<String, Object> params) {
        // 解析问题基本信息
        Issue issue = new Issue();
        if (params.get("projectId") != null) {
            issue.setProjectId(Long.valueOf(params.get("projectId").toString()));
        }
        if (params.get("stageId") != null) {
            issue.setStageId(Long.valueOf(params.get("stageId").toString()));
        }
        issue.setTitle((String) params.get("title"));
        issue.setDescription((String) params.get("description"));
        if (params.get("issueType") != null) {
            issue.setIssueType(Integer.valueOf(params.get("issueType").toString()));
        }
        if (params.get("severity") != null) {
            issue.setSeverity(Integer.valueOf(params.get("severity").toString()));
        }
        // 设置上报人为当前登录用户
        issue.setReporterId(UserContext.getUserId());
        issue.setStatus(0); // 待处理
        // 保存问题记录
        issueService.save(issue);

        // 保存关联图片
        List<String> imageUrls = (List<String>) params.get("imageUrls");
        if (imageUrls != null && !imageUrls.isEmpty()) {
            for (String url : imageUrls) {
                IssueImage image = new IssueImage();
                image.setIssueId(issue.getId());
                image.setImageUrl(url);
                image.setCreateTime(new Date());
                issueImageMapper.insert(image);
            }
        }

        // 通知项目负责人
        if (issue.getProjectId() != null) {
            Project project = projectService.getById(issue.getProjectId());
            if (project != null && project.getManagerId() != null) {
                notificationService.sendNotification(
                        project.getManagerId(),
                        "新问题上报",
                        "项目【" + project.getProjectName() + "】有新问题上报：" + issue.getTitle(),
                        "issue",
                        issue.getId()
                );
            }
        }
        return Result.success();
    }

    /**
     * 修改问题（指派处理人、填写处理方案、变更状态等）
     * 若指派了新的处理人，发送通知
     * @param issue 问题信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody Issue issue) {
        // 若指派了处理人，发送通知
        if (issue.getHandlerId() != null && issue.getId() != null) {
            Issue old = issueService.getById(issue.getId());
            if (old != null && !issue.getHandlerId().equals(old.getHandlerId())) {
                notificationService.sendNotification(
                        issue.getHandlerId(),
                        "问题处理指派",
                        "您被指派处理问题：" + (issue.getTitle() != null ? issue.getTitle() : old.getTitle()),
                        "issue",
                        issue.getId()
                );
            }
        }
        issueService.updateById(issue);
        return Result.success();
    }
}
