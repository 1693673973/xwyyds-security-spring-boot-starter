package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

public interface DataPermissionInfoSource {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    default boolean hasDataPermissionInfo(Method method, @Nullable Class<?> targetClass) {
        return getDataPermissionInfo(method, targetClass) != null;
    }

    @Nullable DataPermissionInfo getDataPermissionInfo(Method method, @Nullable Class<?> targetClass);

}
