package com.xwyyds.interceptor;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.MethodClassKey;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractFallbackAccessControlAttributeSource implements AccessControlAttributeSource {

    private final static Collection<AccessControlAttribute> NULL_ACCESS_CONTROL_ATTRIBUTES = Collections.emptyList();

    private final Log logger = LogFactory.getLog(getClass());

    private final Map<Object, Collection<AccessControlAttribute>> attributeCache = new ConcurrentHashMap<>(1024);

    @Override
    public @Nullable Collection<AccessControlAttribute> getAccessControlAttributes(Method method, @Nullable Class<?> targetClass) {
        return getAccessControlAttributes(method, targetClass, true);
    }

    private @Nullable Collection<AccessControlAttribute> getAccessControlAttributes(Method method, @Nullable Class<?> targetClass, boolean cacheNull) {
        if (ReflectionUtils.isObjectMethod(method)) {
            return null;
        }
        Object cacheKey = getCacheKey(method, targetClass);
        Collection<AccessControlAttribute> cached = attributeCache.get(cacheKey);
        if (cached != null) {
            return cached != NULL_ACCESS_CONTROL_ATTRIBUTES ? cached : null;
        }
        else {
            Collection<AccessControlAttribute> acAttr = computeAccessControlAttributes(method, targetClass);
            if (acAttr != null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("Adding access control method '" + method.getName() + "' with AccessControlAttributes: " + acAttr);
                }
                this.attributeCache.put(cacheKey, acAttr);
            }
            else if (cacheNull) {
                this.attributeCache.put(cacheKey, NULL_ACCESS_CONTROL_ATTRIBUTES);
            }
            return acAttr;
        }
    }

    private Object getCacheKey(Method method, @Nullable Class<?> targetClass) {
        return new MethodClassKey(method, targetClass);
    }

    private @Nullable Collection<AccessControlAttribute> computeAccessControlAttributes(Method method, @Nullable Class<?> targetClass) {
        //根据配置决定是否允许非公共方法
        if (allowPublicMethodsOnly() && !Modifier.isPublic(method.getModifiers())) {
            return null;
        }

        //方法可能在接口上，我们需要获取来自目标类的属性。
        Method specificMethod = AopUtils.getMostSpecificMethod(method, targetClass);

        // 首先尝试目标类中的方法。
        Collection<AccessControlAttribute> acAttrs = findAccessControlAttributes(specificMethod);
        if (acAttrs != null) {
            return acAttrs;
        }

        // 其次尝试目标类上的访问控制属性。
        acAttrs = findAccessControlAttributes(specificMethod.getDeclaringClass());
        if (acAttrs != null && ClassUtils.isUserLevelMethod(specificMethod)) {
            return acAttrs;
        }

        if (specificMethod != method) {
            // 后备方案是查看原始方法。
            acAttrs = findAccessControlAttributes(method);
            if (acAttrs != null) {
                return acAttrs;
            }

            // 最后的备选是原始方法的类。
            acAttrs = findAccessControlAttributes(method.getDeclaringClass());
            if (acAttrs != null && ClassUtils.isUserLevelMethod(method)) {
                return acAttrs;
            }
        }

        return null;
    }

    protected abstract @Nullable Collection<AccessControlAttribute> findAccessControlAttributes(Class<?> clazz);

    protected abstract @Nullable Collection<AccessControlAttribute> findAccessControlAttributes(Method method);

    protected boolean allowPublicMethodsOnly() {
        return false;
    }
}
