package com.xwyyds;

import org.jspecify.annotations.Nullable;

public class DataPermissionException extends SecurityException {

    public DataPermissionException(String message) {
        super(message);
    }

    public DataPermissionException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
