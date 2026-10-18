package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;

public class AnnotationDataPermissionInfoSource extends AbstractFallbackDataPermissionInfoSource {
    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        return super.isCandidateClass(targetClass);
    }

    @Override
    public boolean hasDataPermissionInfo(Method method, @Nullable Class<?> targetClass) {
        return super.hasDataPermissionInfo(method, targetClass);
    }

    @Override
    public @Nullable DataPermissionInfo getDataPermissionInfo(Method method, @Nullable Class<?> targetClass) {
        return null;
    }

    @Override
    protected DataPermissionInfo findDataPermissionInfo(AnnotatedElement element) {
        return null;
    }
}
