package com.windpower.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.common.Result;
import com.windpower.entity.SysLog;
import com.windpower.mapper.SysLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器 - 查询系统操作日志
 */
@RestController
@RequestMapping("/api/log")
@RequiredArgsConstructor
public class SysLogController {

    /** 日志Mapper */
    private final SysLogMapper sysLogMapper;

    /**
     * 分页查询操作日志
     * @param pageNum   页码，默认1
     * @param pageSize  每页条数，默认10
     * @param username  操作用户名（模糊查询）
     * @param operation 操作描述（模糊查询）
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 日志分页数据
     */
    @GetMapping("/page")
    public Result<IPage<SysLog>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        // 构建分页参数
        Page<SysLog> page = new Page<>(pageNum, pageSize);
        // 构建查询条件
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        // 按用户名模糊查询
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysLog::getUsername, username);
        }
        // 按操作描述模糊查询
        if (operation != null && !operation.isEmpty()) {
            wrapper.like(SysLog::getOperation, operation);
        }
        // 按时间范围过滤
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(SysLog::getCreateTime, startTime);
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(SysLog::getCreateTime, endTime);
        }
        // 按创建时间倒序排列
        wrapper.orderByDesc(SysLog::getCreateTime);
        IPage<SysLog> result = sysLogMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
}
