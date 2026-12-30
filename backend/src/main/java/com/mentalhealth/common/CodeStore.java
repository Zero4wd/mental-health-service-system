package com.mentalhealth.common;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 找回密码验证码内存存储：account -> 验证码记录（支持有效期与发送频率限制）
 */
public final class CodeStore {

    private static final Map<String, CodeEntry> STORE = new ConcurrentHashMap<>();

    private CodeStore() {
    }

    /** 同一账号在 5 分钟窗口内最多发送 maxTimes 次 */
    public static boolean canSend(String account, int maxTimes, int windowMinutes) {
        CodeEntry entry = STORE.get(account);
        if (entry == null) {
            return true;
        }
        if (entry.firstSendTime != null && entry.firstSendTime.plusMinutes(windowMinutes).isBefore(LocalDateTime.now())) {
            return true;
        }
        return entry.sendTimes < maxTimes;
    }

    /** 同一验证码最多允许校验错误的次数，超过即作废，防止 6 位验证码被暴力枚举 */
    private static final int MAX_VERIFY_FAILURES = 5;

    public static void put(String account, String code, int expireMinutes) {
        CodeEntry entry = STORE.computeIfAbsent(account, k -> new CodeEntry());
        synchronized (entry) {
            entry.code = code;
            entry.expireTime = LocalDateTime.now().plusMinutes(expireMinutes);
            entry.failTimes = 0;
            if (entry.firstSendTime == null || entry.firstSendTime.plusMinutes(5).isBefore(LocalDateTime.now())) {
                entry.firstSendTime = LocalDateTime.now();
                entry.sendTimes = 1;
            } else {
                entry.sendTimes++;
            }
        }
    }

    public static boolean verify(String account, String code) {
        CodeEntry entry = STORE.get(account);
        if (entry == null) {
            return false;
        }
        synchronized (entry) {
            if (entry.code == null || entry.expireTime == null || entry.expireTime.isBefore(LocalDateTime.now())) {
                STORE.remove(account, entry);
                return false;
            }
            if (code != null && entry.code.equals(code)) {
                return true;
            }
            entry.failTimes++;
            if (entry.failTimes >= MAX_VERIFY_FAILURES) {
                STORE.remove(account, entry);
            }
            return false;
        }
    }

    public static void remove(String account) {
        STORE.remove(account);
    }

    private static class CodeEntry {
        String code;
        LocalDateTime expireTime;
        LocalDateTime firstSendTime;
        int sendTimes;
        int failTimes;
    }
}
