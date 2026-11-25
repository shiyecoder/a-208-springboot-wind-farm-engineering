package com.windpower.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.entity.Issue;
import org.apache.ibatis.annotations.Param;

/**
 * 问题记录Mapper接口
 */
public interface IssueMapper extends BaseMapper<Issue> {

    /** 分页查询问题列表(关联项目、阶段、上报人、处理人信息) */
    IPage<Issue> selectIssuePage(Page<Issue> page,
                                  @Param("projectId") Long projectId,
                                  @Param("issueType") Integer issueType,
                                  @Param("severity") Integer severity,
                                  @Param("status") Integer status);

    /** 分页查询指定用户上报的问题列表 */
    IPage<Issue> selectMyIssuePage(Page<Issue> page,
                                    @Param("reporterId") Long reporterId,
                                    @Param("projectId") Long projectId,
                                    @Param("issueType") Integer issueType,
                                    @Param("severity") Integer severity,
                                    @Param("status") Integer status);
}
