package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.Collection;

public interface AccessControlAttributeSource {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    default boolean hasAccessControlAttribute(Method method, @Nullable Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getAccessControlAttributes(method, targetClass));
    }

    @Nullable Collection<AccessControlAttribute> getAccessControlAttributes(Method method, @Nullable Class<?> targetClass);
}
