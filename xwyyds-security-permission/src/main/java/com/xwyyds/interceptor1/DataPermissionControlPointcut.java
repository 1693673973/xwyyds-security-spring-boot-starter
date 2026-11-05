package com.xwyyds.interceptor1;

import org.jspecify.annotations.Nullable;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.support.StaticMethodMatcherPointcut;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.Method;

public class DataPermissionControlPointcut extends StaticMethodMatcherPointcut {

    private @Nullable DataPermissionControlInfoSource dataPermissionControlInfoSource;

    public DataPermissionControlPointcut() {
        setClassFilter(new DataPermissionControlClassFilter());
    }

    public @Nullable DataPermissionControlInfoSource getDataPermissionControlInfoSource() {
        return this.dataPermissionControlInfoSource;
    }

    public void setDataPermissionControlInfoSource(@Nullable DataPermissionControlInfoSource dataPermissionControlInfoSource) {
        this.dataPermissionControlInfoSource = dataPermissionControlInfoSource;
    }

    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return this.dataPermissionControlInfoSource == null || this.dataPermissionControlInfoSource.hasDataPermissionControlInfo(method, targetClass);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof DataPermissionControlPointcut that &&
                ObjectUtils.nullSafeEquals(this.dataPermissionControlInfoSource, that.dataPermissionControlInfoSource)
        );
    }

    @Override
    public int hashCode() {
        return DataPermissionControlPointcut.class.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getName() + ":" + this.dataPermissionControlInfoSource;
    }

    private final class DataPermissionControlClassFilter implements ClassFilter {

        @Override
        public boolean matches(Class<?> clazz) {
            return dataPermissionControlInfoSource == null || dataPermissionControlInfoSource.isCandidateClass(clazz);
        }

        private DataPermissionControlInfoSource getDataPermissionInfoSource() {
            return dataPermissionControlInfoSource;
        }

        @Override
        public int hashCode() {
            return DataPermissionControlClassFilter.class.hashCode();
        }

        @Override
        public boolean equals(@Nullable Object other) {
            return this == other || (other instanceof DataPermissionControlClassFilter that &&
                    ObjectUtils.nullSafeEquals(this.getDataPermissionInfoSource(), that.getDataPermissionInfoSource())
            );
        }

        @Override
        public String toString() {
            return DataPermissionControlClassFilter.class.getName() + ":" + getDataPermissionInfoSource();
        }
    }
}
