package com.mentalhealth.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 记录用户最近一次密码变更时间（毫秒时间戳），用于重置密码后使已签发 token 失效
 */
public final class PasswordChangeTracker {

    private static final Map<Long, Long> LAST_CHANGE = new ConcurrentHashMap<>();

    private PasswordChangeTracker() {
    }

    public static void mark(Long userId) {
        LAST_CHANGE.put(userId, System.currentTimeMillis());
    }

    public static Long lastChangeAt(Long userId) {
        return LAST_CHANGE.get(userId);
    }
}
