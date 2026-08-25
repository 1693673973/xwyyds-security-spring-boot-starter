package com.xwyyds.exception;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

/**
 * 账号已禁用异常
 * <p>通常是管理员手动封禁
 */
public class DisabledException extends AuthenticationException {

    /**
     * 禁用原因
     */
    private String disabledReason;

    /**
     * 禁用截止时间
     */
    private LocalDateTime disabledAt;

    public DisabledException(String message) {
        super(message);
    }

    public DisabledException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
