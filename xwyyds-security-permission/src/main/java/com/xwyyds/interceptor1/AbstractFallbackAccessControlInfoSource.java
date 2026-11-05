package com.xwyyds.interceptor1;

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
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractFallbackAccessControlInfoSource implements AccessControlInfoSource {

    private final static Collection<AccessControlInfo> NULL_ACCESS_CONTROL_MARK = Collections.emptyList();

    private final Log logger = LogFactory.getLog(getClass());

    private final Map<Object, Collection<AccessControlInfo>> acInfoCache = new ConcurrentHashMap<>(1024);


    @Override
    public boolean hasAccessControlInfo(Method method, @Nullable Class<?> targetClass) {
        return !CollectionUtils.isEmpty(getAccessControlInfos(method, targetClass, false));
    }

    @Override
    public @Nullable Collection<AccessControlInfo> getAccessControlInfos(Method method, @Nullable Class<?> targetClass) {
        return getAccessControlInfos(method, targetClass, true);
    }

    private @Nullable Collection<AccessControlInfo> getAccessControlInfos(Method method, @Nullable Class<?> targetClass, boolean cacheNull) {
        if (ReflectionUtils.isObjectMethod(method)) {
            return null;
        }
        Object cacheKey = getCacheKey(method, targetClass);
        Collection<AccessControlInfo> cached = acInfoCache.get(cacheKey);
        if (cached != null) {
            return cached == NULL_ACCESS_CONTROL_MARK ? null : cached;
        }
        else {
            Collection<AccessControlInfo> acInfos = computeAccessControlInfos(method, targetClass);
            if (acInfos != null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("Adding access control method '" + method.getName() + "' with AccessControlInfos: " + acInfos);
                }
                this.acInfoCache.put(cacheKey, acInfos);
            }
            else if (cacheNull) {
                this.acInfoCache.put(cacheKey, NULL_ACCESS_CONTROL_MARK);
            }
            return acInfos;
        }
    }

    private Object getCacheKey(Method method, @Nullable Class<?> targetClass) {
        return new MethodClassKey(method, targetClass);
    }

    private @Nullable Collection<AccessControlInfo> computeAccessControlInfos(Method method, @Nullable Class<?> targetClass) {
        //根据配置决定是否允许非公共方法
        if (allowPublicMethodsOnly() && !Modifier.isPublic(method.getModifiers())) {
            return null;
        }

        //方法可能在接口上，我们需要获取来自目标类的属性。
        Method specificMethod = AopUtils.getMostSpecificMethod(method, targetClass);

        Collection<AccessControlInfo> acInfos = getMergedAccessControlInfos(specificMethod);

        if (specificMethod != method) {
            acInfos = getMergedAccessControlInfos(method);
        }

        return acInfos;
    }

    private @Nullable Collection<AccessControlInfo> getMergedAccessControlInfos(Method method) {
        Collection<AccessControlInfo> acInfosOnMethod = findAccessControlInfos(method);
        Collection<AccessControlInfo> acInfosOnClass = findAccessControlInfos(method.getDeclaringClass());

        if (acInfosOnClass == null || !ClassUtils.isUserLevelMethod(method)) return acInfosOnMethod;
        else if (acInfosOnMethod == null) return acInfosOnClass;
        else {
            Set<Class<? extends AccessControlInfo>> existedOnMethod = new HashSet<>(2);
            Collection<AccessControlInfo> merged = new ArrayList<>(2);
            for (AccessControlInfo acInfo : acInfosOnMethod) {
                existedOnMethod.add(acInfo.getClass());
                merged.add(acInfo);
            }

            for (AccessControlInfo acInfo : acInfosOnClass) {
                if (!existedOnMethod.contains(acInfo.getClass())) {
                    merged.add(acInfo);
                }
            }
            return merged;
        }
    }

    protected abstract @Nullable Collection<AccessControlInfo> findAccessControlInfos(Class<?> clazz);

    protected abstract @Nullable Collection<AccessControlInfo> findAccessControlInfos(Method method);

    protected boolean allowPublicMethodsOnly() {
        return false;
    }
}
