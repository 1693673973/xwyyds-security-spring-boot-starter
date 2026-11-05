package com.xwyyds.interceptor;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.MethodClassKey;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractPermissionControlAttributeSource implements PermissionControlAttributeSource {

    private static final Collection<PermissionControlAttribute> NULL_PERMISSION_CONTROL_ATTRIBUTES = Collections.emptyList();

    protected final Log logger = LogFactory.getLog(getClass());

    private final Map<Class<?>, Collection<PermissionControlAttribute>> attrCacheOnClass = new ConcurrentHashMap<>(1024);
    private final Map<Object, Collection<PermissionControlAttribute>> attrCacheOnMethod = new ConcurrentHashMap<>(1024);

    @Override
    public boolean hasPermissionControlAttributes(Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getPermissionControlAttributes(targetClass, false));
    }

    @Override
    public boolean hasPermissionControlAttributes(Method method, @Nullable Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getPermissionControlAttributes(method, targetClass, false));
    }

    @Override
    public @Nullable Collection<PermissionControlAttribute> getPermissionControlAttributes(Class<?> targetClass) {
        return getPermissionControlAttributes(targetClass, true);
    }

    private @Nullable Collection<PermissionControlAttribute> getPermissionControlAttributes(Class<?> targetClass, boolean cacheNull) {
        Class<?> cacheKey = targetClass;
        Collection<PermissionControlAttribute> cached = this.attrCacheOnClass.get(cacheKey);
        if (cached != null) {
            return cached != NULL_PERMISSION_CONTROL_ATTRIBUTES ? cached : null;
        }
        else {
            Collection<PermissionControlAttribute> computed = computePermissionControlAttributes(targetClass);
            if (computed != null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("adding PermissionControlAttribute");
                }
                this.attrCacheOnClass.put(cacheKey, computed);
            }
            else if (cacheNull) {
                this.attrCacheOnClass.put(cacheKey, NULL_PERMISSION_CONTROL_ATTRIBUTES);
            }
            return computed;
        }
    }

    @Override
    public @Nullable Collection<PermissionControlAttribute> getPermissionControlAttributes(Method method, @Nullable Class<?> targetClass) {
        return getPermissionControlAttributes(method, targetClass, true);
    }

    private @Nullable Collection<PermissionControlAttribute> getPermissionControlAttributes(Method method, @Nullable Class<?> targetClass, boolean cacheNull) {
        if (ReflectionUtils.isObjectMethod(method)) {
            return null;
        }
        Object cacheKey = getCacheKeyOnMethod(method, targetClass);
        Collection<PermissionControlAttribute> cached = this.attrCacheOnMethod.get(cacheKey);
        if (cached != null) {
            return cached != NULL_PERMISSION_CONTROL_ATTRIBUTES ? cached : null;
        }
        else {
            Collection<PermissionControlAttribute> computed = computePermissionControlAttributes(method, targetClass);
            if (computed != null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("adding PermissionControlAttribute");
                }
                this.attrCacheOnMethod.put(cacheKey, computed);
            }
            else if (cacheNull) {
                this.attrCacheOnMethod.put(cacheKey, NULL_PERMISSION_CONTROL_ATTRIBUTES);
            }
            return computed;
        }

    }

    private Collection<PermissionControlAttribute> computePermissionControlAttributes(Class<?> targetClass) {
        //获取用户定义的类
        Class<?> specificClass = ClassUtils.getUserClass(targetClass);

        Collection<PermissionControlAttribute> pcAttrs = findPermissionControlAttributes(specificClass);
        if (pcAttrs != null) {
            return pcAttrs;
        }
        return null;
    }

    private Collection<PermissionControlAttribute> computePermissionControlAttributes(Method method, @Nullable Class<?> targetClass) {
        // 根据配置，不允许非公共方法。
        if (allowPublicMethodsOnly() && !Modifier.isPublic(method.getModifiers())) {
            return null;
        }
        // 方法可能在接口上，但我们需要来自目标类的元数据。
        // 如果目标类为 null，则方法保持不变。
        Method specificMethod = AopUtils.getMostSpecificMethod(method, targetClass);

        // 首先尝试目标类中的方法。
        Collection<PermissionControlAttribute> pcAttrs = findPermissionControlAttributes(specificMethod);
        if (pcAttrs != null) {
            return pcAttrs;
        }
        //后备方案是查看原始方法。
        if (specificMethod != method) {
            pcAttrs = findPermissionControlAttributes(method);
            if (pcAttrs != null && ClassUtils.isUserLevelMethod(method)) {
                return pcAttrs;
            }
        }
        return null;
    }

    public Object getCacheKeyOnMethod(Method method, @Nullable Class<?> targetClass) {
        return new MethodClassKey(method, targetClass);
    }

    protected boolean allowPublicMethodsOnly() {
        return false;
    }

    protected abstract @Nullable Collection<PermissionControlAttribute> findPermissionControlAttributes(Class<?> targetClass);

    protected abstract @Nullable Collection<PermissionControlAttribute> findPermissionControlAttributes(Method method);

}
