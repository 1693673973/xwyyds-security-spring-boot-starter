package com.xwyyds.exception;

import org.jspecify.annotations.Nullable;

public class BadCredentialsException extends AuthenticationException {

    public BadCredentialsException(String message) {
        super(message);
    }

    public BadCredentialsException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
