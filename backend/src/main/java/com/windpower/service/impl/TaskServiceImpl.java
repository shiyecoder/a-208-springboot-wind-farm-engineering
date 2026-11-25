package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.entity.Task;
import com.windpower.mapper.TaskMapper;
import com.windpower.service.TaskService;
import org.springframework.stereotype.Service;

/**
 * 任务服务实现类
 */
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    /**
     * 分页查询任务列表(支持多条件筛选，关联负责人、阶段、项目名称)
     */
    @Override
    public IPage<Task> getTaskPage(Page<Task> page, Long projectId, Long stageId, Integer status, Long assigneeId, String taskName) {
        return baseMapper.selectTaskPage(page, projectId, stageId, status, assigneeId, taskName);
    }
}
