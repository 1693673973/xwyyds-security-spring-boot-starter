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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractFallbackAccessControlInfoSource implements AccessControlInfoSource {

    private final static Collection<AccessControlInfo> NULL_ACCESS_CONTROL_INFOS = Collections.emptyList();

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
        if (!method.getDeclaringClass().getPackageName().startsWith("com.xwyyds.")) {
            return null;
        }
        Object cacheKey = getCacheKey(method, targetClass);
        Collection<AccessControlInfo> cached = acInfoCache.get(cacheKey);
        if (cached != null) {
            return cached != NULL_ACCESS_CONTROL_INFOS ? cached : null;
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
                this.acInfoCache.put(cacheKey, NULL_ACCESS_CONTROL_INFOS);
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

        // 首先尝试目标类中的方法。
        Collection<AccessControlInfo> acInfosOnSpecificMethod = findAccessControlInfos(specificMethod);

        // 其次尝试目标类上的访问控制属性。
        Collection<AccessControlInfo> acInfosOnSpecificClass = findAccessControlInfos(specificMethod.getDeclaringClass());

        if (specificMethod != method) {
            // 后备方案是查看原始方法。
            Collection<AccessControlInfo> acInfosOnMethod = findAccessControlInfos(method);
            if (acInfosOnMethod != null) {
                acInfosOnSpecificMethod = acInfosOnMethod;
            }

            // 最后的备选是原始方法的类。
            Collection<AccessControlInfo> acInfosOnClass = findAccessControlInfos(method.getDeclaringClass());
            if (acInfosOnClass != null && ClassUtils.isUserLevelMethod(method)) {
                acInfosOnSpecificClass = acInfosOnClass;
            }
        }

        return combine(acInfosOnSpecificMethod, acInfosOnSpecificClass);
    }

    private @Nullable Collection<AccessControlInfo> combine(@Nullable Collection<AccessControlInfo> acInfosOnClass, @Nullable Collection<AccessControlInfo> acInfosOnMethod) {
        if (acInfosOnClass == null) return acInfosOnMethod;
        else if (acInfosOnMethod == null) return acInfosOnClass;
        else {
            Collection<AccessControlInfo> combined = new ArrayList<>(acInfosOnClass.size() + acInfosOnMethod.size());
            combined.addAll(acInfosOnClass);
            combined.addAll(acInfosOnMethod);
            return combined;
        }
    }

    protected abstract @Nullable Collection<AccessControlInfo> findAccessControlInfos(Class<?> clazz);

    protected abstract @Nullable Collection<AccessControlInfo> findAccessControlInfos(Method method);

    protected boolean allowPublicMethodsOnly() {
        return false;
    }
}
