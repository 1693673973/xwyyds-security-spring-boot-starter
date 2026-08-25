package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.support.StaticMethodMatcherPointcut;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.Method;
import java.util.Objects;

public final class AccessControlAttributeSourcePointcut extends StaticMethodMatcherPointcut {

    private @Nullable AccessControlAttributeSource accessControlAttributeSource;

    public AccessControlAttributeSourcePointcut() {
        setClassFilter(new AccessControlClassFilter());
    }

    public void setAccessControlAttributeSource(@Nullable AccessControlAttributeSource accessControlAttributeSource) {
        this.accessControlAttributeSource = accessControlAttributeSource;
    }

    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return this.accessControlAttributeSource == null || this.accessControlAttributeSource.hasAccessControlAttribute(method, targetClass);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof AccessControlAttributeSourcePointcut that &&
                ObjectUtils.nullSafeEquals(this.accessControlAttributeSource, that.accessControlAttributeSource));
    }

    @Override
    public int hashCode() {
        return AccessControlAttributeSourcePointcut.class.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getName() + ":" + this.accessControlAttributeSource;
    }

    private final class AccessControlClassFilter implements ClassFilter {

        @Override
        public boolean matches(Class<?> clazz) {
            return accessControlAttributeSource == null || accessControlAttributeSource.isCandidateClass(clazz);
        }

        private AccessControlAttributeSource getAccessControlAttributeSource() {
            return accessControlAttributeSource;
        }

        @Override
        public boolean equals(@Nullable Object other) {
            return this == other || (other instanceof AccessControlClassFilter that &&
                    ObjectUtils.nullSafeEquals(getAccessControlAttributeSource(), that.getAccessControlAttributeSource()));
        }

        @Override
        public int hashCode() {
            return AccessControlClassFilter.class.hashCode();
        }

        @Override
        public String toString() {
            return AccessControlClassFilter.class.getName() + ":" + getAccessControlAttributeSource();
        }
    }
}
