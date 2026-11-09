package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.context.expression.CachedExpressionEvaluator;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.util.Assert;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class PermissionExpressionEvaluator extends CachedExpressionEvaluator {

    private final Map<ExpressionKey, Expression> conditionCache = new ConcurrentHashMap<>(64);

    private final PermissionEvaluationContextFactory evaluationContextFactory;

    PermissionExpressionEvaluator(PermissionEvaluationContextFactory evaluationContextFactory) {
        super();
        this.evaluationContextFactory = evaluationContextFactory;
        this.evaluationContextFactory.setParameterNameDiscoverer(this::getParameterNameDiscoverer);
    }

    public ClassPermissionEvaluationContext createStandardEvaluationContext(Class<? extends PermissionControlAttribute> attrType, Object target, Class<?> targetClass) {
        PermissionExpressionRootObject rootObject = null;

        if (RequiresRolesAttribute.class.isAssignableFrom(attrType)) {
            rootObject = new RequiresRolesExpressionRootObject(target, targetClass);
        }
        else if (RequiresPermissionsAttribute.class.isAssignableFrom(attrType)) {
            rootObject = new RequiresPermissionsExpressionRootObject(target, targetClass);
        }
        else if (AccessControlAttribute.class.isAssignableFrom(attrType)) {
            rootObject = new AccessControlPermissionExpressionRootObject(target, targetClass);
        }
        ClassPermissionEvaluationContext evaluationContext = this.evaluationContextFactory.forClass(rootObject);
        return evaluationContext;
    }

    public MethodPermissionEvaluationContext createMethodEvaluationContext(Class<? extends PermissionControlAttribute> attrType, Method method, @Nullable Object[] args, Object target, Class<?> targetClass, Method targetMethod) {
        MethodPermissionExpressionRootObject rootObject = null;

        if (RequiresRolesAttribute.class.isAssignableFrom(attrType)) {
            rootObject = new MethodRequiresRolesExpressionRootObject(target, targetClass, method, args);
        }
        else if (RequiresPermissionsAttribute.class.isAssignableFrom(attrType)) {
            rootObject = new MethodRequiresPermissionsExpressionRootObject(target, targetClass, method, args);
        }
        else if (AccessControlAttribute.class.isAssignableFrom(attrType)) {
            rootObject = new MethodAccessControlPermissionExpressionRootObject(target, targetClass, method, args);
        }
        MethodPermissionEvaluationContext evaluationContext = this.evaluationContextFactory.forMethod(rootObject, targetMethod, args);
        return evaluationContext;
    }

    public boolean condition(String conditionExpression, AnnotatedElementKey classOrMethodKey, EvaluationContext evalContext) {
        return Boolean.TRUE.equals(getExpression(conditionCache, classOrMethodKey, conditionExpression).getValue(evalContext, Boolean.class));
    }

    public void clear() {
        this.conditionCache.clear();
    }
}
