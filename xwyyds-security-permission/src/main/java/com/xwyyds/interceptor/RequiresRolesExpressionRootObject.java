package com.xwyyds.interceptor;

class RequiresRolesExpressionRootObject extends PermissionExpressionRootObject implements RequiresRolesOperations{

    public RequiresRolesExpressionRootObject(Object target, Class<?> targetClass) {
        super(target, targetClass);
    }

    @Override
    public boolean hasRole(String role) {
        return role.equals("ADMIN");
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
