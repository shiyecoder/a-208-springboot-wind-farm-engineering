package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.entity.Issue;
import com.windpower.entity.IssueImage;
import com.windpower.mapper.IssueImageMapper;
import com.windpower.mapper.IssueMapper;
import com.windpower.service.IssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问题记录服务实现类
 */
@Service
public class IssueServiceImpl extends ServiceImpl<IssueMapper, Issue> implements IssueService {

    @Autowired
    private IssueImageMapper issueImageMapper;

    /**
     * 分页查询问题列表，同时加载每条问题对应的图片
     */
    @Override
    public IPage<Issue> getIssuePage(Page<Issue> page, Long projectId, Integer issueType, Integer severity, Integer status) {
        IPage<Issue> issuePage = baseMapper.selectIssuePage(page, projectId, issueType, severity, status);
        // 为每条问题记录加载关联的图片列表
        for (Issue issue : issuePage.getRecords()) {
            LambdaQueryWrapper<IssueImage> imgWrapper = new LambdaQueryWrapper<>();
            imgWrapper.eq(IssueImage::getIssueId, issue.getId());
            issue.setImages(issueImageMapper.selectList(imgWrapper));
        }
        return issuePage;
    }

    /**
     * 分页查询当前用户上报的问题列表
     */
    @Override
    public IPage<Issue> getMyIssuePage(Page<Issue> page, Long userId, Long projectId, Integer issueType, Integer severity, Integer status) {
        IPage<Issue> issuePage = baseMapper.selectMyIssuePage(page, userId, projectId, issueType, severity, status);
        for (Issue issue : issuePage.getRecords()) {
            LambdaQueryWrapper<IssueImage> imgWrapper = new LambdaQueryWrapper<>();
            imgWrapper.eq(IssueImage::getIssueId, issue.getId());
            issue.setImages(issueImageMapper.selectList(imgWrapper));
        }
        return issuePage;
    }
}
