package com.xwyyds.interceptor;

import com.xwyyds.Authentication;
import com.xwyyds.context.SecurityContextHolder;

class RequiresRolesExpressionRootObject extends PermissionExpressionRootObject implements RequiresRolesOperations {

    private final RequiresRolesOperationsEvaluator evaluator;

    public RequiresRolesExpressionRootObject(Object target, Class<?> targetClass) {
        super(target, targetClass);
        this.evaluator = new RequiresRolesOperationsEvaluator(null);
    }

    public RequiresRolesExpressionRootObject(Object target, Class<?> targetClass,
                                             RequiresRolesOperationsEvaluator evaluator) {
        super(target, targetClass);
        this.evaluator = evaluator;
    }

    @Override
    public boolean hasRole(String role) {
        return this.evaluator.hasRole(getAuthentication(), role);
    }

    @Override
    public boolean hasAnyRoles(String... roles) {
        return this.evaluator.hasAnyRoles(getAuthentication(), roles);
    }

    @Override
    public boolean hasAllRoles(String... roles) {
        return this.evaluator.hasAllRoles(getAuthentication(), roles);
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
