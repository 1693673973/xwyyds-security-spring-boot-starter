package com.xwyyds.interceptor1;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

public interface DataPermissionControlInfoSource {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    default boolean hasDataPermissionControlInfo(Method method, @Nullable Class<?> targetClass) {
        return getDataPermissionControlInfo(method, targetClass) != null;
    }

    @Nullable DataPermissionControlInfo getDataPermissionControlInfo(Method method, @Nullable Class<?> targetClass);

}
