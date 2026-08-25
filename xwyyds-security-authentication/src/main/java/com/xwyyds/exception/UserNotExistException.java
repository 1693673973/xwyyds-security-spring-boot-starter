package com.xwyyds.exception;

import org.jspecify.annotations.Nullable;

/**
 * 用户不存在异常
 */
public class UserNotExistException extends AuthenticationException {
    public UserNotExistException(String message) {
        super(message);
    }

    public UserNotExistException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
