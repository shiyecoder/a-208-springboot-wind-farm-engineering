package com.windpower.util;

/**
 * 用户上下文工具类 - 基于ThreadLocal存储当前登录用户信息
 * 在JWT拦截器中设置，在Controller/Service中获取
 */
public class UserContext {

    /** 存储当前用户ID的ThreadLocal */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    /** 存储当前用户名的ThreadLocal */
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();

    /** 设置当前用户ID */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /** 获取当前用户ID */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /** 设置当前用户名 */
    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    /** 获取当前用户名 */
    public static String getUsername() {
        return USERNAME.get();
    }

    /** 清除ThreadLocal，防止内存泄漏（在拦截器afterCompletion中调用） */
    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
    }
}
