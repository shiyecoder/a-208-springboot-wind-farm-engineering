package com.windpower.controller;

import com.windpower.common.Result;
import com.windpower.entity.Stage;
import com.windpower.entity.StageTemplate;
import com.windpower.mapper.StageTemplateMapper;
import com.windpower.service.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 施工阶段控制器 - 阶段管理及模板导入
 */
@RestController
@RequestMapping("/api/stage")
@RequiredArgsConstructor
public class StageController {

    /** 阶段服务 */
    private final StageService stageService;
    /** 阶段模板Mapper */
    private final StageTemplateMapper stageTemplateMapper;

    /**
     * 查询项目阶段列表（按排序号排序）
     * @param projectId 项目ID
     * @return 阶段列表
     */
    @GetMapping("/list")
    public Result<List<Stage>> list(@RequestParam Long projectId) {
        List<Stage> stages = stageService.getStagesByProjectId(projectId);
        return Result.success(stages);
    }

    /**
     * 新增施工阶段
     * @param stage 阶段信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody Stage stage) {
        stageService.save(stage);
        return Result.success();
    }

    /**
     * 修改施工阶段
     * @param stage 阶段信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody Stage stage) {
        stageService.updateById(stage);
        return Result.success();
    }

    /**
     * 删除施工阶段
     * @param id 阶段ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        stageService.removeById(id);
        return Result.success();
    }

    /**
     * 从模板导入阶段到指定项目
     * @param projectId 项目ID
     * @return 操作结果
     */
    @PostMapping("/import/{projectId}")
    public Result<?> importTemplate(@PathVariable Long projectId) {
        stageService.importTemplate(projectId);
        return Result.success();
    }

    /**
     * 获取所有阶段模板
     * @return 阶段模板列表
     */
    @GetMapping("/templates")
    public Result<List<StageTemplate>> templates() {
        List<StageTemplate> templates = stageTemplateMapper.selectList(null);
        return Result.success(templates);
    }
}
