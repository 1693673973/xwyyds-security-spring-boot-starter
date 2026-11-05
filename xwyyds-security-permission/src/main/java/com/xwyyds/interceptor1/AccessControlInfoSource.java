package com.xwyyds.interceptor1;

import org.jspecify.annotations.Nullable;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.Collection;

@FunctionalInterface
public interface AccessControlInfoSource {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    default boolean hasAccessControlInfo(Method method, @Nullable Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getAccessControlInfos(method, targetClass));
    }

    @Nullable Collection<AccessControlInfo> getAccessControlInfos(Method method, @Nullable Class<?> targetClass);
}
