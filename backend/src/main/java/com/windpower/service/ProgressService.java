package com.windpower.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.Progress;

import java.util.List;

/**
 * 进度填报服务接口
 */
public interface ProgressService extends IService<Progress> {

    /**
     * 分页查询进度填报列表
     * @param page       分页参数
     * @param projectId  项目ID
     * @param status     审批状态
     * @param reporterId 填报人ID
     * @return 进度分页数据
     */
    IPage<Progress> getProgressPage(Page<Progress> page, Long projectId, Integer status, Long reporterId);

    /**
     * 审批进度填报
     * @param id           进度ID
     * @param status       审批状态(1-通过 2-驳回)
     * @param rejectReason 驳回原因
     * @param approveBy    审批人ID
     */
    void approve(Long id, Integer status, String rejectReason, Long approveBy);

    /**
     * 提交进度填报(含图片)
     * @param progress  进度信息
     * @param imageUrls 图片URL列表
     */
    void submitProgress(Progress progress, List<String> imageUrls);
}
