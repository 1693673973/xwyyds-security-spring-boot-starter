package com.xwyyds.interceptor;

import com.xwyyds.AccessControlManager;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;

import java.lang.reflect.Method;
import java.util.Collection;

public class AccessControlInterceptor extends AccessControlAspectSupport implements MethodInterceptor {

    @Override
    public @Nullable Object invoke(MethodInvocation invocation) throws Throwable {
        Class<?> targetClass = invocation.getThis() != null ? AopUtils.getTargetClass(invocation.getThis()) : null;
        Method method = invocation.getMethod();
        AccessControlInfoSource source = getAccessControlInfoSource();
        final Collection<AccessControlInfo> acInfos = source.getAccessControlInfos(method, targetClass);
        check(acInfos);
        return invocation.proceed();
    }

    private void check(@Nullable Collection<AccessControlInfo> acInfos) {
        if (acInfos == null || acInfos.isEmpty()) return;
        for (AccessControlInfo acInfo : acInfos) {
            check(acInfo);
        }
    }
}
