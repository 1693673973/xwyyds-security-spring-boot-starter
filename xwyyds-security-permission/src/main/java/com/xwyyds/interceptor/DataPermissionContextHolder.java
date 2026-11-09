package com.xwyyds.interceptor;


import org.jspecify.annotations.Nullable;

public abstract class DataPermissionContextHolder {

    private static final ThreadLocal<DataPermissionContext> contexts = new ThreadLocal<>();

    private DataPermissionContextHolder() {
    }

    public static void set(@Nullable DataPermissionContext context) {
        if (context == null) {
            contexts.remove();
        }
        else {
            contexts.set(context);
        }
    }

    public static @Nullable DataPermissionContext get() {
        return contexts.get();
    }

    public static void clear() {
        contexts.remove();
    }

}
