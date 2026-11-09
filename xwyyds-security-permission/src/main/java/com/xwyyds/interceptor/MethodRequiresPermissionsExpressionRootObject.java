package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

class MethodRequiresPermissionsExpressionRootObject extends MethodPermissionExpressionRootObject implements RequiresPermissionsOperations {

    public MethodRequiresPermissionsExpressionRootObject(Object target, Class<?> targetClass, Method method, @Nullable Object[] args) {
        super(target, targetClass, method, args);
    }

    @Override
    public boolean hasPermission(String permission) {
        return permission.equals("book:read");
    }

    @Override
    public boolean hasAnyPermission(String... permissions) {
        return false;
    }

    @Override
    public boolean hasAllPermission(String... permissions) {
        return false;
    }
}
