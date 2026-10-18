package com.xwyyds.interceptor;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.MethodClassKey;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractFallbackDataPermissionInfoSource implements DataPermissionInfoSource {

    private final static DataPermissionInfo NULL_DATA_PERMISSION_INFO = new DataPermissionInfo(null);

    private final Log logger = LogFactory.getLog(getClass());

    private final Map<Object, DataPermissionInfo> dpInfoCache = new ConcurrentHashMap<>(1024);

    @Override
    public boolean hasDataPermissionInfo(Method method, @Nullable Class<?> targetClass) {
        return getDataPermissionInfo(method, targetClass, false) != null;
    }

    @Override
    public @Nullable DataPermissionInfo getDataPermissionInfo(Method method, @Nullable Class<?> targetClass) {
        return getDataPermissionInfo(method, targetClass, true);
    }

    public @Nullable DataPermissionInfo getDataPermissionInfo(Method method, @Nullable Class<?> targetClass, boolean cacheNull) {
        if (ReflectionUtils.isObjectMethod(method)) {
            return null;
        }

        Object cacheKey = getCacheKey(method, targetClass);
        DataPermissionInfo cached = this.dpInfoCache.get(cacheKey);

        if (cached != null) {
            return cached != NULL_DATA_PERMISSION_INFO ? cached : null;
        }
        else {
            DataPermissionInfo dpInfo = computeDataPermissionInfo(method, targetClass);
            if (dpInfo != null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("Adding DataPermissionInfo into cache");
                }
                this.dpInfoCache.put(cacheKey, dpInfo);
            }
            else if (cacheNull) {
                this.dpInfoCache.put(cacheKey, NULL_DATA_PERMISSION_INFO);
            }
            return dpInfo;
        }
    }


    private @Nullable DataPermissionInfo computeDataPermissionInfo(Method method, @Nullable Class<?> targetClass) {
        if (allowPublicMethodsOnly() && !Modifier.isPublic(method.getModifiers())) {
            return null;
        }

        Method specificMethod = AopUtils.getMostSpecificMethod(method, targetClass);
        DataPermissionInfo dpInfo = findDataPermissionInfo(specificMethod);

        if (dpInfo == null) {
            dpInfo = findDataPermissionInfo(specificMethod.getDeclaringClass());
        }
        return dpInfo;
    }

    protected abstract DataPermissionInfo findDataPermissionInfo(AnnotatedElement element);


    private Object getCacheKey(Method method, @Nullable Class<?> targetClass) {
        return new MethodClassKey(method, targetClass);
    }

    protected boolean allowPublicMethodsOnly() {
        return false;
    }
}
