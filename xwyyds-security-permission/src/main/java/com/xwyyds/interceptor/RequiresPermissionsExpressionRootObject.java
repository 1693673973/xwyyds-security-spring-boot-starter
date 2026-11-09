package com.xwyyds.interceptor;

class RequiresPermissionsExpressionRootObject extends PermissionExpressionRootObject implements RequiresPermissionsOperations {

    public RequiresPermissionsExpressionRootObject(Object target, Class<?> targetClass) {
        super(target, targetClass);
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
}
