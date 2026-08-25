package com.fitness.security;

import com.fitness.common.BusinessException;

/**
 * 当前登录用户上下文（ThreadLocal）
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    public static void set(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        Long id = USER_ID.get();
        if (id == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return id;
    }

    public static void clear() {
        USER_ID.remove();
    }
}
