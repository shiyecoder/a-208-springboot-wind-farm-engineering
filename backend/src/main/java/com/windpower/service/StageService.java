package com.windpower.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.Stage;

import java.util.List;

/**
 * 施工阶段服务接口
 */
public interface StageService extends IService<Stage> {

    /**
     * 根据项目ID查询阶段列表(按排序号排序)
     * @param projectId 项目ID
     * @return 阶段列表
     */
    List<Stage> getStagesByProjectId(Long projectId);

    /**
     * 从阶段模板导入阶段到指定项目
     * @param projectId 项目ID
     */
    void importTemplate(Long projectId);
}
