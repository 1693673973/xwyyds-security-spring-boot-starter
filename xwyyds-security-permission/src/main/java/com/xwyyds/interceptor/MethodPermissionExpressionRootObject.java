package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

public class MethodPermissionExpressionRootObject extends PermissionExpressionRootObject {

    private final Method method;

    private final @Nullable Object[] args;

    public MethodPermissionExpressionRootObject(Object target, Class<?> targetClass,
                                                Method method, @Nullable Object[] args) {
        super(target, targetClass);
        this.method = method;
        this.args = args;
    }

    public Method getMethod() {
        return method;
    }

    public @Nullable Object[] getArgs() {
        return args;
    }
}
