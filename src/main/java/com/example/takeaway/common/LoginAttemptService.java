package com.example.takeaway.common;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 登录失败次数限制：同一账号连续输错 5 次密码，锁定 20 分钟。
 *
 * 计数保存在本机内存中，应用重启后清零；
 * 多实例部署时需要改用 Redis 等共享存储。
 */
@Component
public class LoginAttemptService {

    /** 允许的最大连续失败次数 */
    private static final int MAX_FAILURES = 5;

    /** 锁定时长：20 分钟 */
    private static final long LOCK_MILLIS = 20 * 60 * 1000L;

    private final ConcurrentMap<String, Attempt> attempts = new ConcurrentHashMap<>();

    /**
     * 生成计数 key：区分商户端/用户端，并忽略账号首尾空格和大小写，
     * 避免用 Admin、ADMIN 这类写法绕过次数限制。
     */
    public static String key(String scope, String username) {
        return scope + ":" + username.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 登录前检查：处于锁定期直接拒绝，不查询数据库、不校验密码
     */
    public void checkLocked(String key) {
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (attempt.lockedUntil > now) {
            throw new BusinessException(ApiStatus.LOCKED, lockMessage(attempt.lockedUntil - now));
        }
        // 锁定期已过，清理旧记录，下次从 0 开始计数
        if (attempt.lockedUntil > 0) {
            attempts.remove(key, attempt);
        }
    }

    /**
     * 记录一次密码错误。
     * 第 5 次失败时立即抛出锁定提示；未达到上限时返回，
     * 由调用方继续返回统一的“账号或密码错误”。
     */
    public void recordFailure(String key) {
        long now = System.currentTimeMillis();
        Attempt attempt = attempts.compute(key, (k, old) -> {
            if (old == null) {
                return new Attempt(1, 0);
            }
            if (old.lockedUntil > now) {
                return old;
            }
            // 上次锁定已过期，失败次数重新从 0 开始
            int failures = (old.lockedUntil > 0 ? 0 : old.failures) + 1;
            if (failures >= MAX_FAILURES) {
                return new Attempt(failures, now + LOCK_MILLIS);
            }
            return new Attempt(failures, 0);
        });
        if (attempt.lockedUntil > now) {
            throw new BusinessException(ApiStatus.LOCKED, lockMessage(attempt.lockedUntil - now));
        }
    }

    /**
     * 登录成功后清空失败记录
     */
    public void clear(String key) {
        attempts.remove(key);
    }

    private String lockMessage(long remainingMillis) {
        long minutes = Math.max(1, (remainingMillis + 59_999) / 60_000);
        return "密码错误次数过多，账号已锁定，请 " + minutes + " 分钟后再试";
    }

    /**
     * 不可变记录，保证并发读取时看到完整状态
     */
    private static final class Attempt {

        private final int failures;
        private final long lockedUntil;

        private Attempt(int failures, long lockedUntil) {
            this.failures = failures;
            this.lockedUntil = lockedUntil;
        }
    }
}
