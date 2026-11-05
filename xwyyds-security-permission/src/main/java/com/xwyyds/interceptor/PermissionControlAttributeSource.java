package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.Collection;

public interface PermissionControlAttributeSource {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    default boolean hasPermissionControlAttributes(Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getPermissionControlAttributes(targetClass));
    }

    default boolean hasPermissionControlAttributes(Method method, @Nullable Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getPermissionControlAttributes(method, targetClass));
    }

    @Nullable Collection<PermissionControlAttribute> getPermissionControlAttributes(Class<?> targetClass);

    @Nullable Collection<PermissionControlAttribute> getPermissionControlAttributes(Method method, @Nullable Class<?> targetClass);

}
