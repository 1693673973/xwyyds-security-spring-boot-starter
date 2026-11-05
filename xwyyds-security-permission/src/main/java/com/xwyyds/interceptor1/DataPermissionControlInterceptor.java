package com.xwyyds.interceptor1;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;

import java.lang.reflect.Method;

public class DataPermissionControlInterceptor extends DataPermissionControlAspectSupport implements MethodInterceptor {

    @Override
    public @Nullable Object invoke(MethodInvocation invocation) throws Throwable {
        Class<?> targetClass = invocation.getThis() != null ? AopUtils.getTargetClass(invocation.getThis()) : null;
        Method method = invocation.getMethod();
        return invokeWithinDataPermissionControl(method, targetClass, invocation);
    }

}
