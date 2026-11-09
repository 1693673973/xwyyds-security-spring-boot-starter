package com.xwyyds.interceptor;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.lang.reflect.Method;

public class PermissionInterceptor extends PermissionAspectSupport implements MethodInterceptor {

    @Override
    public @Nullable Object invoke(final MethodInvocation invocation) throws Throwable {
        Method method = invocation.getMethod();
        logger.info("PermissionInterceptor 拦截到"+method.getName()+"方法调用");

        Object target = invocation.getThis();
        Assert.notNull(target, "target must not be null!");
        return execute(target, method, invocation.getArguments(), invocation::proceed);
    }

}
