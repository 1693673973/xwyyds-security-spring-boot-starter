package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

class MethodAccessControlPermissionExpressionRootObject extends MethodPermissionExpressionRootObject implements RequiresRolesOperations,RequiresPermissionsOperations{
    public MethodAccessControlPermissionExpressionRootObject(Object target, Class<?> targetClass, Method method, @Nullable Object[] args) {
        super(target, targetClass, method, args);
    }

    @Override
    public boolean hasPermission(String permission) {
        return false;
    }

    @Override
    public boolean hasAnyPermission(String... permissions) {
        return false;
    }

    @Override
    public boolean hasAllPermission(String... permissions) {
        return false;
    }

    @Override
    public boolean hasRole(String role) {
        return false;
    }

    @Override
    public boolean hasAnyRoles(String... roles) {
        return false;
    }

    @Override
    public boolean hasAllRoles(String... roles) {
        return false;
    }
}
