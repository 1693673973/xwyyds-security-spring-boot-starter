package com.xwyyds.interceptor;

class AccessControlPermissionExpressionRootObject extends PermissionExpressionRootObject implements RequiresRolesOperations, RequiresPermissionsOperations {

    public AccessControlPermissionExpressionRootObject(Object target, Class<?> targetClass) {
        super(target, targetClass);
    }

    @Override
    public boolean hasPermission(String permission) {
        return "book:read,write".equals(permission);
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
