package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.function.SingletonSupplier;

import java.lang.reflect.Method;
import java.util.function.Supplier;

class PermissionEvaluationContextFactory {

    private final StandardEvaluationContext original;

    private @Nullable Supplier<ParameterNameDiscoverer> parameterNameDiscoverer;

    PermissionEvaluationContextFactory(StandardEvaluationContext original) {
        this.original = original;
    }

    public void setParameterNameDiscoverer(Supplier<ParameterNameDiscoverer> parameterNameDiscoverer) {
        this.parameterNameDiscoverer = parameterNameDiscoverer;
    }

    public @Nullable ParameterNameDiscoverer getParameterNameDiscoverer() {
        if (this.parameterNameDiscoverer == null) {
            this.parameterNameDiscoverer = SingletonSupplier.of(new DefaultParameterNameDiscoverer());
        }
        return parameterNameDiscoverer.get();
    }

    public ClassPermissionEvaluationContext forClass(PermissionExpressionRootObject rootObject) {
        ClassPermissionEvaluationContext evaluationContext = new ClassPermissionEvaluationContext(rootObject);
        this.original.applyDelegatesTo(evaluationContext);
        return evaluationContext;
    }

    public MethodPermissionEvaluationContext forMethod(MethodPermissionExpressionRootObject rootObject, Method targetMethod, @Nullable Object[] args) {
        MethodPermissionEvaluationContext evaluationContext = new MethodPermissionEvaluationContext(rootObject, targetMethod, args, getParameterNameDiscoverer());
        this.original.applyDelegatesTo(evaluationContext);
        return evaluationContext;
    }
}
