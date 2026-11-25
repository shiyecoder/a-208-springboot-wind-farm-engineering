package com.windpower.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.Issue;

/**
 * 问题记录服务接口
 */
public interface IssueService extends IService<Issue> {

    /**
     * 分页查询问题列表(支持多条件筛选)
     * @param page      分页参数
     * @param projectId 项目ID
     * @param issueType 问题类型
     * @param severity  严重程度
     * @param status    处理状态
     * @return 问题分页数据
     */
    IPage<Issue> getIssuePage(Page<Issue> page, Long projectId, Integer issueType, Integer severity, Integer status);

    /**
     * 分页查询当前用户上报的问题列表
     */
    IPage<Issue> getMyIssuePage(Page<Issue> page, Long userId, Long projectId, Integer issueType, Integer severity, Integer status);
}
