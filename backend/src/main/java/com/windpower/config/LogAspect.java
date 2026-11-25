package com.windpower.config;

import com.windpower.service.SysLogService;
import com.windpower.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

/**
 * AOP日志切面 - 自动记录Controller层关键操作日志
 * 拦截所有POST/PUT/DELETE请求方法
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogAspect {

    private final SysLogService sysLogService;

    /** 切入点：所有Controller中的public方法 */
    @Pointcut("execution(* com.windpower.controller..*.*(..))")
    public void controllerPointcut() {}

    /**
     * 环绕通知：记录增删改操作日志
     */
    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取HTTP请求信息
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        String method = request.getMethod();

        // 仅记录写操作（POST/PUT/DELETE），跳过GET和登录/注册接口
        if ("GET".equalsIgnoreCase(method)) {
            return joinPoint.proceed();
        }
        String uri = request.getRequestURI();
        if (uri.contains("/auth/login") || uri.contains("/auth/register")) {
            return joinPoint.proceed();
        }

        // 执行目标方法
        Object result = joinPoint.proceed();

        // 异步记录日志（不影响主流程）
        try {
            Long userId = UserContext.getUserId();
            String username = UserContext.getUsername();
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            String operation = resolveOperation(method, className, methodName);
            String params = resolveParams(joinPoint.getArgs());
            String ip = request.getRemoteAddr();

            sysLogService.saveLog(userId, username, operation, method + " " + uri, params, ip);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }

        return result;
    }

    /** 根据HTTP方法和类名生成操作描述 */
    private String resolveOperation(String httpMethod, String className, String methodName) {
        String module = className.replace("Controller", "");
        String action = switch (httpMethod.toUpperCase()) {
            case "POST" -> "新增";
            case "PUT" -> "修改";
            case "DELETE" -> "删除";
            default -> httpMethod;
        };
        return action + module + "(" + methodName + ")";
    }

    /** 提取请求参数摘要（限制长度防止日志过大） */
    private String resolveParams(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        try {
            String params = Arrays.toString(args);
            return params.length() > 500 ? params.substring(0, 500) : params;
        } catch (Exception e) {
            return null;
        }
    }
}
