package com.windpower.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.entity.Stage;
import com.windpower.entity.StageTemplate;
import com.windpower.mapper.StageMapper;
import com.windpower.mapper.StageTemplateMapper;
import com.windpower.service.StageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 施工阶段服务实现类
 */
@Service
public class StageServiceImpl extends ServiceImpl<StageMapper, Stage> implements StageService {

    @Autowired
    private StageTemplateMapper stageTemplateMapper;

    /**
     * 根据项目ID查询阶段列表，按排序号升序排列
     */
    @Override
    public List<Stage> getStagesByProjectId(Long projectId) {
        LambdaQueryWrapper<Stage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Stage::getProjectId, projectId)
               .orderByAsc(Stage::getSortOrder);
        return this.list(wrapper);
    }

    /**
     * 从阶段模板导入阶段到指定项目
     * 读取模板表所有记录，为项目创建对应阶段，权重平均分配
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importTemplate(Long projectId) {
        // 查询所有阶段模板，按排序号排序
        LambdaQueryWrapper<StageTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(StageTemplate::getSortOrder);
        List<StageTemplate> templates = stageTemplateMapper.selectList(wrapper);

        if (templates.isEmpty()) {
            return;
        }

        // 计算每个阶段的默认权重（平均分配）
        BigDecimal weight = new BigDecimal(100)
                .divide(new BigDecimal(templates.size()), 2, RoundingMode.HALF_UP);

        // 根据模板创建阶段
        for (StageTemplate template : templates) {
            Stage stage = new Stage();
            stage.setProjectId(projectId);
            stage.setStageName(template.getStageName());
            stage.setDescription(template.getDescription());
            stage.setSortOrder(template.getSortOrder());
            stage.setWeight(weight);
            stage.setStatus(0); // 未开始
            stage.setProgress(BigDecimal.ZERO);
            this.save(stage);
        }
    }
}
