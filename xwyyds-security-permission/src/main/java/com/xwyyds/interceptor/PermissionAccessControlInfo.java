package com.xwyyds.interceptor;

import com.xwyyds.annotation.PermissionAccessControl;

import java.lang.annotation.Annotation;

public class PermissionAccessControlInfo implements AccessControlInfo {

    private final String permissionExpression;

    public PermissionAccessControlInfo(String permissionExpression) {
        this.permissionExpression = permissionExpression;
    }

    @Override
    public Class<? extends Annotation> accessControlType() {
        return PermissionAccessControl.class;
    }

    public String requiredPermission() {
        return this.permissionExpression;
    }

    public String getResourceName() {
        String[] split = permissionExpression.split(":");
        return split[0];
    }

    @Override
    public String toString() {
        return this.permissionExpression;
    }
}
