package com.xwyyds;

import org.jspecify.annotations.Nullable;
import org.springframework.core.NestedRuntimeException;

public abstract class SecurityException extends NestedRuntimeException {

    public SecurityException(String message) {
        super(message);
    }

    public SecurityException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
