package com.windpower.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.windpower.entity.SysLog;
import com.windpower.mapper.SysLogMapper;
import com.windpower.service.SysLogService;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 操作日志服务实现类
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    /**
     * 保存操作日志记录
     */
    @Override
    public void saveLog(Long userId, String username, String operation, String method, String params, String ip) {
        SysLog sysLog = new SysLog();
        sysLog.setUserId(userId);
        sysLog.setUsername(username);
        sysLog.setOperation(operation);
        sysLog.setMethod(method);
        sysLog.setParams(params);
        sysLog.setIp(ip);
        sysLog.setCreateTime(new Date());
        this.save(sysLog);
    }
}
