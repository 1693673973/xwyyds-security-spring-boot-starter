package com.xwyyds.exception;

import com.xwyyds.SecurityException;
import org.jspecify.annotations.Nullable;

public abstract class AuthenticationException extends SecurityException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

}
