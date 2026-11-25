package com.windpower.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.entity.Progress;
import org.apache.ibatis.annotations.Param;

/**
 * 进度填报Mapper接口
 */
public interface ProgressMapper extends BaseMapper<Progress> {

    /** 分页查询进度列表(关联任务、项目、阶段、用户信息) */
    IPage<Progress> selectProgressPage(Page<Progress> page,
                                        @Param("projectId") Long projectId,
                                        @Param("status") Integer status,
                                        @Param("reporterId") Long reporterId);
}
