package com.windpower.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.Task;

/**
 * 任务服务接口
 */
public interface TaskService extends IService<Task> {

    /**
     * 分页查询任务列表(支持多条件筛选)
     * @param page       分页参数
     * @param projectId  项目ID
     * @param stageId    阶段ID
     * @param status     任务状态
     * @param assigneeId 负责人ID
     * @param taskName   任务名称(模糊查询)
     * @return 任务分页数据
     */
    IPage<Task> getTaskPage(Page<Task> page, Long projectId, Long stageId, Integer status, Long assigneeId, String taskName);
}
