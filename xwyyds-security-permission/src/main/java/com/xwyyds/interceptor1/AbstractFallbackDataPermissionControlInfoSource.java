package com.xwyyds.interceptor1;

import com.xwyyds.DataPermissionException;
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

public abstract class AbstractFallbackDataPermissionControlInfoSource implements DataPermissionControlInfoSource {

    private static final DataPermissionControlInfo NULL_DATA_PERMISSION_CONTROL_INFO = new DataPermissionControlInfo("", "", null);

    private final Log logger = LogFactory.getLog(getClass());

    private final Map<Object, DataPermissionControlInfo> cache = new ConcurrentHashMap<>(1024);

    @Override
    public boolean hasDataPermissionControlInfo(Method method, @Nullable Class<?> targetClass) {
        return getDataPermissionControlInfo(method, targetClass, false) != null;
    }

    @Override
    public @Nullable DataPermissionControlInfo getDataPermissionControlInfo(Method method, @Nullable Class<?> targetClass) {
        return getDataPermissionControlInfo(method, targetClass, true);
    }

    private @Nullable DataPermissionControlInfo getDataPermissionControlInfo(Method method, @Nullable Class<?> targetClass, boolean cacheNull) {
        if (ReflectionUtils.isObjectMethod(method)) {
            return null;
        }

        Object cacheKey = getCacheKey(method, targetClass);
        DataPermissionControlInfo cached = this.cache.get(cacheKey);

        if (cached != null) {
            return cached != NULL_DATA_PERMISSION_CONTROL_INFO ? cached : null;
        }
        else {
            DataPermissionControlInfo info = computeDataPermissionControlInfo(method, targetClass);
            if (info != null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("Adding DataPermissionControlInfo into cache");
                }
                this.cache.put(cacheKey, info);
            }
            else if (cacheNull) {
                this.cache.put(cacheKey, NULL_DATA_PERMISSION_CONTROL_INFO);
            }
            return info;
        }
    }

    private @Nullable DataPermissionControlInfo computeDataPermissionControlInfo(Method method, @Nullable Class<?> targetClass) {
        if (allowPublicMethodsOnly() && !Modifier.isPublic(method.getModifiers())) {
            return null;
        }

        Method specificMethod = AopUtils.getMostSpecificMethod(method, targetClass);
        DataPermissionControlInfo info = findDataPermissionControlInfo(specificMethod);

        if (info == null) {
            info = findDataPermissionControlInfo(specificMethod.getDeclaringClass());
        }
        else if (info.isIncomplete()) {
            DataPermissionControlInfo infoOnClass = findDataPermissionControlInfo(specificMethod.getDeclaringClass());
            info = info.merge(infoOnClass);
        }

        if (info != null && info.isIncomplete()) {
            throw new DataPermissionException("DataPermissionControlInfo is incomplete!");
        }
        return info;
    }


    protected abstract @Nullable DataPermissionControlInfo findDataPermissionControlInfo(AnnotatedElement element);


    private Object getCacheKey(Method method, @Nullable Class<?> targetClass) {
        return new MethodClassKey(method, targetClass);
    }

    protected boolean allowPublicMethodsOnly() {
        return false;
    }
}
