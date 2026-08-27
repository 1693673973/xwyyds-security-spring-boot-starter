package com.xwyyds;

import org.jspecify.annotations.Nullable;

public class AccessControlException extends SecurityException {

    public AccessControlException(String message) {
        super(message);
    }

    public AccessControlException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
