package com.xwyyds;

import org.jspecify.annotations.Nullable;
import org.springframework.core.NestedCheckedException;

public abstract class SecurityCheckedException extends NestedCheckedException {

    public SecurityCheckedException(String message) {
        super(message);
    }

    public SecurityCheckedException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
