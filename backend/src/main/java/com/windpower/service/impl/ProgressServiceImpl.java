package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.common.BusinessException;
import com.windpower.entity.Progress;
import com.windpower.entity.ProgressImage;
import com.windpower.entity.Project;
import com.windpower.entity.Stage;
import com.windpower.entity.Task;
import com.windpower.mapper.ProgressImageMapper;
import com.windpower.mapper.ProgressMapper;
import com.windpower.mapper.ProjectMapper;
import com.windpower.mapper.StageMapper;
import com.windpower.mapper.TaskMapper;
import com.windpower.service.ProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 进度填报服务实现类
 */
@Service
public class ProgressServiceImpl extends ServiceImpl<ProgressMapper, Progress> implements ProgressService {

    @Autowired
    private ProgressImageMapper progressImageMapper;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private StageMapper stageMapper;

    @Autowired
    private ProjectMapper projectMapper;

    /**
     * 分页查询进度填报列表，同时加载每条进度对应的图片
     */
    @Override
    public IPage<Progress> getProgressPage(Page<Progress> page, Long projectId, Integer status, Long reporterId) {
        IPage<Progress> progressPage = baseMapper.selectProgressPage(page, projectId, status, reporterId);
        // 为每条进度记录加载关联的图片列表
        for (Progress progress : progressPage.getRecords()) {
            LambdaQueryWrapper<ProgressImage> imgWrapper = new LambdaQueryWrapper<>();
            imgWrapper.eq(ProgressImage::getProgressId, progress.getId());
            progress.setImages(progressImageMapper.selectList(imgWrapper));
        }
        return progressPage;
    }

    /**
     * 审批进度填报
     * 审批通过时同步更新对应任务的完成百分比
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, Integer status, String rejectReason, Long approveBy) {
        Progress progress = this.getById(id);
        if (progress == null) {
            throw new BusinessException("进度记录不存在");
        }
        // 更新审批状态
        progress.setStatus(status);
        progress.setApproveBy(approveBy);
        progress.setApproveTime(new Date());
        // 驳回时记录原因
        if (status == 2) {
            progress.setRejectReason(rejectReason);
        }
        this.updateById(progress);

        // 审批通过时，更新对应任务的完成百分比
        if (status == 1 && progress.getTaskId() != null) {
            Task task = taskMapper.selectById(progress.getTaskId());
            if (task != null) {
                task.setProgress(progress.getPercentage());
                // 如果进度达到100%，将任务标记为已完成
                if (progress.getPercentage().intValue() >= 100) {
                    task.setStatus(2); // 已完成
                    task.setActualEndDate(new Date());
                } else if (task.getStatus() == 0) {
                    // 如果任务还是待处理状态，变更为进行中
                    task.setStatus(1);
                    if (task.getActualStartDate() == null) {
                        task.setActualStartDate(new Date());
                    }
                }
                taskMapper.updateById(task);

                // 级联更新阶段进度
                updateStageProgress(progress.getStageId());
                // 级联更新项目进度
                updateProjectProgress(progress.getProjectId());
            }
        }
    }

    /**
     * 提交进度填报：保存进度记录和关联图片
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitProgress(Progress progress, List<String> imageUrls) {
        // 设置默认待审批状态
        progress.setStatus(0);
        progress.setReportDate(new Date());
        this.save(progress);

        // 保存进度图片
        if (imageUrls != null && !imageUrls.isEmpty()) {
            for (String url : imageUrls) {
                ProgressImage image = new ProgressImage();
                image.setProgressId(progress.getId());
                image.setImageUrl(url);
                image.setCreateTime(new Date());
                progressImageMapper.insert(image);
            }
        }
    }

    /**
     * 根据阶段下所有任务的平均进度，更新阶段进度
     */
    private void updateStageProgress(Long stageId) {
        if (stageId == null) return;
        Stage stage = stageMapper.selectById(stageId);
        if (stage == null) return;

        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getStageId, stageId).eq(Task::getIsDeleted, 0);
        List<Task> tasks = taskMapper.selectList(wrapper);

        if (!tasks.isEmpty()) {
            double avgProgress = tasks.stream()
                    .mapToDouble(t -> t.getProgress() != null ? t.getProgress().doubleValue() : 0)
                    .average().orElse(0);
            stage.setProgress(new java.math.BigDecimal(String.format("%.2f", avgProgress)));
            // 根据进度更新阶段状态
            if (avgProgress >= 100) {
                stage.setStatus(2); // 已完成
                if (stage.getActualEndDate() == null) stage.setActualEndDate(new Date());
            } else if (avgProgress > 0) {
                stage.setStatus(1); // 进行中
                if (stage.getActualStartDate() == null) stage.setActualStartDate(new Date());
            }
            stageMapper.updateById(stage);
        }
    }

    /**
     * 根据各阶段加权进度，更新项目整体进度
     */
    private void updateProjectProgress(Long projectId) {
        if (projectId == null) return;
        Project project = projectMapper.selectById(projectId);
        if (project == null) return;

        LambdaQueryWrapper<Stage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Stage::getProjectId, projectId).eq(Stage::getIsDeleted, 0);
        List<Stage> stages = stageMapper.selectList(wrapper);

        if (!stages.isEmpty()) {
            double totalWeight = stages.stream()
                    .mapToDouble(s -> s.getWeight() != null ? s.getWeight().doubleValue() : 0)
                    .sum();
            if (totalWeight > 0) {
                double weightedProgress = stages.stream()
                        .mapToDouble(s -> {
                            double w = s.getWeight() != null ? s.getWeight().doubleValue() : 0;
                            double p = s.getProgress() != null ? s.getProgress().doubleValue() : 0;
                            return w * p / 100;
                        }).sum();
                double projectProgress = weightedProgress / totalWeight * 100;
                project.setProgress(new java.math.BigDecimal(String.format("%.2f", projectProgress)));
            } else {
                // 无权重时用平均值
                double avgProgress = stages.stream()
                        .mapToDouble(s -> s.getProgress() != null ? s.getProgress().doubleValue() : 0)
                        .average().orElse(0);
                project.setProgress(new java.math.BigDecimal(String.format("%.2f", avgProgress)));
            }
            projectMapper.updateById(project);
        }
    }
}
