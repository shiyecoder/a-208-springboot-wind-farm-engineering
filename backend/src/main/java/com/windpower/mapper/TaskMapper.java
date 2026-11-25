package com.windpower.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.entity.Task;
import org.apache.ibatis.annotations.Param;

/**
 * 任务Mapper接口
 */
public interface TaskMapper extends BaseMapper<Task> {

    /** 分页查询任务列表(关联负责人、阶段、项目名称) */
    IPage<Task> selectTaskPage(Page<Task> page,
                                @Param("projectId") Long projectId,
                                @Param("stageId") Long stageId,
                                @Param("status") Integer status,
                                @Param("assigneeId") Long assigneeId,
                                @Param("taskName") String taskName);
}
