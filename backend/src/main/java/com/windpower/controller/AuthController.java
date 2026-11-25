package com.windpower.controller;

import com.windpower.common.Result;
import com.windpower.entity.SysUser;
import com.windpower.service.AuthService;
import com.windpower.service.SysLogService;
import com.windpower.service.SysUserService;
import com.windpower.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 认证控制器 - 处理登录、注册和获取用户信息
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /** 认证服务 */
    private final AuthService authService;
    /** 日志服务 */
    private final SysLogService sysLogService;
    /** 用户服务 */
    private final SysUserService sysUserService;

    /**
     * 用户登录
     * @param params 包含username和password的参数
     * @param request HTTP请求（用于获取IP）
     * @return token和用户信息
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params,
                                              HttpServletRequest request) {
        // 获取用户名和密码
        String username = params.get("username");
        String password = params.get("password");
        // 调用认证服务进行登录
        Map<String, Object> data = authService.login(username, password);
        // 记录登录日志
        Map<String, Object> userInfo = (Map<String, Object>) data.get("user");
        Long userId = Long.valueOf(userInfo.get("id").toString());
        sysLogService.saveLog(userId, username, "用户登录", "POST /api/auth/login", null, request.getRemoteAddr());
        return Result.success(data);
    }

    /**
     * 用户注册
     * @param user 注册用户信息
     * @return 操作结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        // 调用认证服务进行注册
        authService.register(user);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     * @return 用户信息（含角色，排除密码）
     */
    @GetMapping("/info")
    public Result<SysUser> info() {
        // 从上下文获取当前用户ID
        Long userId = UserContext.getUserId();
        // 查询用户详情（含角色信息）
        SysUser user = sysUserService.getUserWithRole(userId);
        if (user != null) {
            // 清空密码字段，不返回给前端
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 用户登出
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<?> logout() {
        // JWT无状态，服务端仅返回成功，前端清除token即可
        return Result.success();
    }
}
