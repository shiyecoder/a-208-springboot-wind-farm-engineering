package com.windpower.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.windpower.entity.SysLog;

/**
 * 操作日志服务接口
 */
public interface SysLogService extends IService<SysLog> {

    /**
     * 保存操作日志
     * @param userId    操作用户ID
     * @param username  操作用户名
     * @param operation 操作描述
     * @param method    请求方法
     * @param params    请求参数
     * @param ip        IP地址
     */
    void saveLog(Long userId, String username, String operation, String method, String params, String ip);
}
