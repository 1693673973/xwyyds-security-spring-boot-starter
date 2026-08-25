package com.xwyyds.exception;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public class CredentialsExpiredException extends AuthenticationException {

    private LocalDateTime expiredTime;

    public CredentialsExpiredException(String message) {
        super(message);
    }

    public CredentialsExpiredException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
