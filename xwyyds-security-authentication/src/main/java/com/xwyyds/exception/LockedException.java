package com.xwyyds.exception;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

/**
 * 账号锁定异常
 * <p>通常是用户密码输入错误多次，或者触发风控等原因
 */
public class LockedException extends AuthenticationException {

    /**
     * 锁定截止时间
     */
    private LocalDateTime lockedAt;

    public LockedException(String message) {
        super(message);
    }

    public LockedException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
