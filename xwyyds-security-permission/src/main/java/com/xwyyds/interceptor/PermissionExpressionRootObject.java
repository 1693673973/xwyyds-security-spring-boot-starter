package com.xwyyds.interceptor;


class PermissionExpressionRootObject {

    private final Object target;

    private final Class<?> targetClass;

    public PermissionExpressionRootObject(Object target, Class<?> targetClass) {
        this.target = target;
        this.targetClass = targetClass;
    }

    public Object getTarget() {
        return target;
    }

    public Class<?> getTargetClass() {
        return targetClass;
    }
}
