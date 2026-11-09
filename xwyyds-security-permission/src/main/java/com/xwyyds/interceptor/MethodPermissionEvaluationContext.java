package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.ParameterNameDiscoverer;

import java.lang.reflect.Method;

public class MethodPermissionEvaluationContext extends MethodBasedEvaluationContext {

    public MethodPermissionEvaluationContext(@Nullable Object rootObject, Method method,
                                             @Nullable Object[] arguments, ParameterNameDiscoverer parameterNameDiscoverer) {
        super(rootObject, method, arguments, parameterNameDiscoverer);
    }
}
