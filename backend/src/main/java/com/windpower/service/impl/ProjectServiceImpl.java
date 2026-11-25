package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.entity.Project;
import com.windpower.mapper.ProjectMapper;
import com.windpower.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 项目服务实现类
 */
@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    /**
     * 分页查询项目列表(关联负责人姓名)
     */
    @Override
    public IPage<Project> getProjectPage(Page<Project> page, String projectName, Integer status, Long managerId) {
        return baseMapper.selectProjectPage(page, projectName, status, managerId);
    }

    /**
     * 查询项目详情(含负责人信息)
     */
    @Override
    public Project getProjectDetail(Long id) {
        return baseMapper.selectProjectDetail(id);
    }

    /**
     * 生成项目编号，格式：WP + 年份 + 4位序号
     * 例如：WP20260001
     */
    @Override
    public String generateProjectCode() {
        int year = LocalDate.now().getYear();
        String prefix = "WP" + year;
        // 查询当前年份已有的项目数量
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Project::getProjectCode, prefix);
        long count = this.count(wrapper);
        // 生成4位序号，不足补零
        String sequence = String.format("%04d", count + 1);
        return prefix + sequence;
    }
}
