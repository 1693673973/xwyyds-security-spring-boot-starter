package com.xwyyds.interceptor;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;

import java.lang.reflect.Method;
import java.util.Collection;

public class AccessControlInterceptor extends AccessControlAspectSupport implements MethodInterceptor {

    @Override
    public @Nullable Object invoke(MethodInvocation invocation) throws Throwable {
        Class<?> targetClass = invocation.getThis() != null ? AopUtils.getTargetClass(invocation.getThis()) : null;
        Method method = invocation.getMethod();
        AccessControlAttributeSource source = getAccessControlAttributeSource();
        final Collection<AccessControlAttribute> acAttrs = source.getAccessControlAttributes(method, targetClass);
        if (acAttrs!=null) {
            System.out.println("执行访问控制!");
            for (AccessControlAttribute acAttr : acAttrs) {
                Object value = acAttr.getValue();
                System.out.println(value);
            }
        }
        return invocation.proceed();
    }
}
