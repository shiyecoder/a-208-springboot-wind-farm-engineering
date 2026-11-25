package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.Project;
import com.windpower.entity.ProjectMember;
import com.windpower.mapper.ProjectMemberMapper;
import com.windpower.service.ProjectService;
import com.windpower.service.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 项目控制器 - 项目管理及成员管理
 */
@RestController
@RequestMapping("/api/project")
@RequiredArgsConstructor
public class ProjectController {

    /** 项目服务 */
    private final ProjectService projectService;
    /** 项目成员Mapper */
    private final ProjectMemberMapper projectMemberMapper;
    /** 施工阶段服务 */
    private final StageService stageService;

    /**
     * 分页查询项目列表
     * @param pageNum     页码，默认1
     * @param pageSize    每页条数，默认10
     * @param projectName 项目名称（模糊查询）
     * @param status      项目状态
     * @param managerId   负责人ID
     * @return 项目分页数据
     */
    @GetMapping("/page")
    public Result<IPage<Project>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long managerId) {
        // 构建分页参数
        Page<Project> page = new Page<>(pageNum, pageSize);
        // 调用服务查询
        IPage<Project> result = projectService.getProjectPage(page, projectName, status, managerId);
        return Result.success(result);
    }

    /**
     * 查询项目详情（含负责人信息）
     * @param id 项目ID
     * @return 项目详情
     */
    @GetMapping("/{id}")
    public Result<Project> getById(@PathVariable Long id) {
        Project project = projectService.getProjectDetail(id);
        return Result.success(project);
    }

    /**
     * 新增项目（自动生成项目编号）
     * @param project 项目信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody Project project) {
        // 自动生成项目编号
        project.setProjectCode(projectService.generateProjectCode());
        projectService.save(project);
        return Result.success();
    }

    /**
     * 修改项目
     * @param project 项目信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody Project project) {
        projectService.updateById(project);
        return Result.success();
    }

    /**
     * 删除项目
     * @param id 项目ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        projectService.removeById(id);
        return Result.success();
    }

    /**
     * 获取项目成员列表（含用户信息）
     * @param id 项目ID
     * @return 成员列表
     */
    @GetMapping("/{id}/members")
    public Result<List<ProjectMember>> getMembers(@PathVariable Long id) {
        List<ProjectMember> members = projectMemberMapper.selectMembersWithUser(id);
        return Result.success(members);
    }

    /**
     * 添加项目成员
     * @param id     项目ID
     * @param member 成员信息（userId, role）
     * @return 操作结果
     */
    @PostMapping("/{id}/members")
    public Result<?> addMember(@PathVariable Long id, @RequestBody ProjectMember member) {
        // 设置项目ID和加入时间
        member.setProjectId(id);
        member.setJoinTime(new Date());
        projectMemberMapper.insert(member);
        return Result.success();
    }

    /**
     * 移除项目成员
     * @param projectId 项目ID
     * @param userId    用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{projectId}/members/{userId}")
    public Result<?> removeMember(@PathVariable Long projectId, @PathVariable Long userId) {
        // 根据项目ID和用户ID删除关联记录
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, projectId)
               .eq(ProjectMember::getUserId, userId);
        projectMemberMapper.delete(wrapper);
        return Result.success();
    }

    /**
     * 获取所有项目列表（下拉选择用）
     * @return 项目列表
     */
    @GetMapping("/list")
    public Result<List<Project>> list() {
        List<Project> list = projectService.list();
        return Result.success(list);
    }
}
