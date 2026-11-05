package com.xwyyds.interceptor1;

import org.jspecify.annotations.Nullable;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.support.StaticMethodMatcherPointcut;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.Method;

public final class AccessControlInfoSourcePointcut extends StaticMethodMatcherPointcut {

    private @Nullable AccessControlInfoSource accessControlInfoSource;

    public AccessControlInfoSourcePointcut() {
        setClassFilter(new AccessControlClassFilter());
    }

    public void setAccessControlInfoSource(@Nullable AccessControlInfoSource accessControlInfoSource) {
        this.accessControlInfoSource = accessControlInfoSource;
    }

    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return this.accessControlInfoSource == null || this.accessControlInfoSource.hasAccessControlInfo(method, targetClass);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof AccessControlInfoSourcePointcut that &&
                ObjectUtils.nullSafeEquals(this.accessControlInfoSource, that.accessControlInfoSource));
    }

    @Override
    public int hashCode() {
        return AccessControlInfoSourcePointcut.class.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getName() + ":" + this.accessControlInfoSource;
    }

    private final class AccessControlClassFilter implements ClassFilter {

        @Override
        public boolean matches(Class<?> clazz) {
            return accessControlInfoSource == null || accessControlInfoSource.isCandidateClass(clazz);
        }

        private AccessControlInfoSource getAccessControlInfoSource() {
            return accessControlInfoSource;
        }

        @Override
        public boolean equals(@Nullable Object other) {
            return this == other || (other instanceof AccessControlClassFilter that &&
                    ObjectUtils.nullSafeEquals(getAccessControlInfoSource(), that.getAccessControlInfoSource()));
        }

        @Override
        public int hashCode() {
            return AccessControlClassFilter.class.hashCode();
        }

        @Override
        public String toString() {
            return AccessControlClassFilter.class.getName() + ":" + getAccessControlInfoSource();
        }
    }
}
