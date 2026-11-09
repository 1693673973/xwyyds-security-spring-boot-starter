package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

class MethodRequiresRolesExpressionRootObject extends MethodPermissionExpressionRootObject implements RequiresRolesOperations {

    public MethodRequiresRolesExpressionRootObject(Object target, Class<?> targetClass, Method method, @Nullable Object[] args) {
        super(target, targetClass, method, args);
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
