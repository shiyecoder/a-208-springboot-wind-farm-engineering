package com.windpower.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.Project;

/**
 * 项目服务接口
 */
public interface ProjectService extends IService<Project> {

    /**
     * 分页查询项目列表
     * @param page        分页参数
     * @param projectName 项目名称(模糊查询)
     * @param status      项目状态
     * @param managerId   负责人ID
     * @return 项目分页数据
     */
    IPage<Project> getProjectPage(Page<Project> page, String projectName, Integer status, Long managerId);

    /**
     * 查询项目详情(含负责人信息)
     * @param id 项目ID
     * @return 项目详情
     */
    Project getProjectDetail(Long id);

    /**
     * 生成项目编号，格式：WP + 年份 + 序号
     * @return 项目编号
     */
    String generateProjectCode();
}
