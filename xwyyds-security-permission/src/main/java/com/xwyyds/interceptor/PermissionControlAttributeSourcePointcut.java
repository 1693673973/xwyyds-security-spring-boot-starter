package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.support.StaticMethodMatcherPointcut;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.Method;

public class PermissionControlAttributeSourcePointcut extends StaticMethodMatcherPointcut {

    private @Nullable PermissionControlAttributeSource pcAttrSource;

    public PermissionControlAttributeSourcePointcut() {
        setClassFilter(new PermissionControlAttributeSourceClassFilter());
    }

    public void setPermissionControlAttributeSource(@Nullable PermissionControlAttributeSource pcAttrSource) {
        this.pcAttrSource = pcAttrSource;
    }

    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return this.pcAttrSource == null ||
                this.pcAttrSource.hasPermissionControlAttributes(targetClass) ||
                this.pcAttrSource.hasPermissionControlAttributes(method, targetClass);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof PermissionControlAttributeSourcePointcut that &&
                ObjectUtils.nullSafeEquals(this.pcAttrSource, that.pcAttrSource));
    }

    @Override
    public int hashCode() {
        return PermissionControlAttributeSourcePointcut.class.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getName() + ": " + this.pcAttrSource;
    }

    private class PermissionControlAttributeSourceClassFilter implements ClassFilter {
        @Override
        public boolean matches(Class<?> clazz) {
            return pcAttrSource == null || pcAttrSource.isCandidateClass(clazz);
        }

        private @Nullable PermissionControlAttributeSource getPermissionControlAttributeSource() {
            return pcAttrSource;
        }

        @Override
        public boolean equals(@Nullable Object other) {
            return this == other || (other instanceof PermissionControlAttributeSourceClassFilter that &&
                    ObjectUtils.nullSafeEquals(getPermissionControlAttributeSource(), that.getPermissionControlAttributeSource()));
        }

        @Override
        public int hashCode() {
            return PermissionControlAttributeSourceClassFilter.class.hashCode();
        }

        @Override
        public String toString() {
            return getClass().getName() + ": " + getPermissionControlAttributeSource();
        }

    }
}
