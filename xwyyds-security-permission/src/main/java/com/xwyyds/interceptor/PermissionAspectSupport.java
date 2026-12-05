package com.xwyyds.interceptor;

import com.xwyyds.AccessControlException;
import com.xwyyds.Actions;
import com.xwyyds.DataPermission;
import com.xwyyds.DataPermissionException;
import com.xwyyds.scope.Scope;
import com.xwyyds.support.GenericPermission;
import com.xwyyds.support.PermissionActions;
import com.xwyyds.support.PermissionResources;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.core.BridgeMethodResolver;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.*;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class PermissionAspectSupport implements BeanFactoryAware, InitializingBean {

    protected final Log logger = LogFactory.getLog(getClass());

    private final Map<PermissionControlAttributeCacheKey, PermissionControlAttributeMetadata> metadataCache = new ConcurrentHashMap<>(1024);

    private final StandardEvaluationContext originalEvaluationContext = new StandardEvaluationContext();

    private final PermissionExpressionEvaluator evaluator = new PermissionExpressionEvaluator(new PermissionEvaluationContextFactory(this.originalEvaluationContext));

    private @Nullable PermissionControlAttributeSource permissionControlAttributeSource;

    private @Nullable BeanFactory beanFactory;

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    public @Nullable PermissionControlAttributeSource getPermissionControlAttributeSource() {
        return this.permissionControlAttributeSource;
    }

    public void setPermissionControlAttributeSource(@Nullable PermissionControlAttributeSource permissionControlAttributeSource) {
        this.permissionControlAttributeSource = permissionControlAttributeSource;
    }

    @Override
    public void afterPropertiesSet() {
        Assert.notNull(permissionControlAttributeSource, "PermissionControlAttributeSource must not be null!");
    }

    protected @Nullable Object execute(Object target, Method method, @Nullable Object[] args, final InvocationCallback invocation) throws Throwable {
        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(target);
        PermissionControlAttributeSource permissionControlAttributeSource = getPermissionControlAttributeSource();
        if (permissionControlAttributeSource != null) {
            if (permissionControlAttributeSource.hasPermissionControlAttributes(targetClass)) {
                //执行类级别的权限控制
                Collection<PermissionControlAttribute> attributesOnClass = permissionControlAttributeSource.getPermissionControlAttributes(targetClass);
                if (!CollectionUtils.isEmpty(attributesOnClass)) {
                    executeWithinClass(new PermissionControlContexts(attributesOnClass, target, method, targetClass, args, true));
                }
            }
            if (permissionControlAttributeSource.hasPermissionControlAttributes(method, targetClass)) {
                //执行方法级别的权限控制
                Collection<PermissionControlAttribute> attributesOnMethod = permissionControlAttributeSource.getPermissionControlAttributes(method, targetClass);
                if (!CollectionUtils.isEmpty(attributesOnMethod)) {
                    return executeWithinMethod(invocation, method, new PermissionControlContexts(attributesOnMethod, target, method, targetClass, args, false));
                }
            }
        }
        return invocation.invoke();
    }

    //类上面的权限控制条件不应该依赖于具体的方法
    private void executeWithinClass(PermissionControlContexts contexts) throws Throwable {
        executeAccessControl(contexts.getAccessControlContexts());
        executeDataPermissionControl(null, null, contexts.getDataPermissionContexts());
    }

    private @Nullable Object executeWithinMethod(InvocationCallback invocation, Method method, PermissionControlContexts contexts) throws Throwable {
        executeAccessControl(contexts.getAccessControlContexts());
        return executeDataPermissionControl(invocation, method, contexts.getDataPermissionContexts());
    }

    private void executeAccessControl(Collection<PermissionControlContext> accessControlContexts) {
        if (!accessControlContexts.isEmpty()) {
            for (PermissionControlContext accessControlContext : accessControlContexts) {
                if (!accessControlContext.isConditionPass()) {
                    throw new AccessControlException("您没有权限访问该资源!");
                }
            }
        }
    }

    private @Nullable Object executeDataPermissionControl(@Nullable InvocationCallback invocation, @Nullable Method method, Collection<PermissionControlContext> permissionControlContexts) throws Throwable {
        if (!permissionControlContexts.isEmpty()) {
            boolean requireInvokeMethod = false;
            for (PermissionControlContext permissionControlContext : permissionControlContexts) {
                if (permissionControlContext.isConditionPass()) {
                    if (invocation == null || method == null) {
                        executeClassDataPermissionControl(permissionControlContext);
                    }
                    else {
                        executeMethodDataPermissionControl(permissionControlContext);
                        requireInvokeMethod = true;
                    }
                }
            }
            if (invocation != null && requireInvokeMethod) {
                return invokeOperation(invocation);
            }
        }
        return null;
    }

    private void executeClassDataPermissionControl(PermissionControlContext dataPermissionControlContext) {
        //1.根据当前类对应的资源获取允许访问的方法集合
        //2.判断当前调用的方法是否在允许访问的方法集合内
        Collection<String> methods = Collections.singleton("*");
        if (!methods.contains("*") && !methods.contains(dataPermissionControlContext.method.getName())) {
            throw new DataPermissionException("您没有权限访问" + dataPermissionControlContext.method.getName() + "方法！");
        }
    }

    private void executeMethodDataPermissionControl(PermissionControlContext dataPermissionControlContext) throws Throwable {
        //1.根据资源和操作获取权限作用域
        //2.将作用域信息放到数据权限控制上下文中
        //3.调用底层方法
        PermissionControlAttribute attribute = dataPermissionControlContext.metadata.attribute;
        if (attribute instanceof DataPermissionControlAttribute attr) {
            String resource = attr.getResource();
            Set<String> actions = attr.getActions();
            Collection<DataPermission> dataPermissions = List.of(new GenericPermission(PermissionResources.ofData(resource, "/datapath"),
                    PermissionActions.of(actions.toArray(new String[0])),
                    new Scope(null)));
            DataPermissionContext dataPermissionContext = new DataPermissionContext(dataPermissions);
            DataPermissionContextHolder.set(dataPermissionContext);
        }
    }

    protected @Nullable Object invokeOperation(InvocationCallback invoker) throws Throwable {
        return invoker.invoke();
    }

    @FunctionalInterface
    protected interface InvocationCallback {
        @Nullable Object invoke() throws Throwable;
    }

    private static class PermissionControlAttributeCacheKey implements Comparable<PermissionControlAttributeCacheKey> {

        private final PermissionControlAttribute permissionControlAttribute;

        private final AnnotatedElementKey annotatedElementKey;

        public PermissionControlAttributeCacheKey(PermissionControlAttribute permissionControlAttribute, Class<?> targetClass) {
            this.permissionControlAttribute = permissionControlAttribute;
            this.annotatedElementKey = new AnnotatedElementKey(targetClass, null);
        }

        public PermissionControlAttributeCacheKey(PermissionControlAttribute permissionControlAttribute, Method method, @Nullable Class<?> targetClass) {
            this.permissionControlAttribute = permissionControlAttribute;
            this.annotatedElementKey = new AnnotatedElementKey(method, targetClass);
        }

        @Override
        public boolean equals(@Nullable Object other) {
            return this == other || (other instanceof PermissionControlAttributeCacheKey that && this.permissionControlAttribute.equals(that.permissionControlAttribute) && this.annotatedElementKey.equals(that.annotatedElementKey));
        }

        @Override
        public int hashCode() {
            return this.permissionControlAttribute.hashCode() * 31 + this.annotatedElementKey.hashCode();
        }

        @Override
        public int compareTo(PermissionControlAttributeCacheKey other) {
            int result = this.permissionControlAttribute.getName().compareTo(other.permissionControlAttribute.getName());
            if (result == 0) {
                result = this.annotatedElementKey.compareTo(other.annotatedElementKey);
            }
            return result;
        }
    }

    protected static class PermissionControlAttributeMetadata {

        private final PermissionControlAttribute attribute;

        private final @Nullable Method method;//当前调用的方法，可能为代理方法

        private final Class<?> targetClass;//实际声明注解的目标类

        private final @Nullable Method targetMethod;//目标类中的目标方法

        private final AnnotatedElementKey classOrMethodKey;

        private PermissionControlAttributeMetadata(PermissionControlAttribute attribute, Class<?> targetClass, @Nullable Method method) {
            this.attribute = attribute;
            this.method = method != null ? BridgeMethodResolver.findBridgedMethod(method) : null;
            this.targetClass = targetClass;
            this.targetMethod = method != null && !Proxy.isProxyClass(targetClass) ? AopUtils.getMostSpecificMethod(method, targetClass) : this.method;
            this.classOrMethodKey = method != null ? new AnnotatedElementKey(targetMethod, targetClass) : new AnnotatedElementKey(targetClass, null);
        }
    }

    protected class PermissionControlContext {

        private final PermissionControlAttributeMetadata metadata;

        private final Object target;

        private final Method method;

        private final @Nullable Object[] args;

        private @Nullable Boolean conditionPassing;

        private final boolean onClass;

        protected PermissionControlContext(PermissionControlAttributeMetadata metadata, Object target, Method method, @Nullable Object[] args, boolean onClass) {
            this.metadata = metadata;
            this.target = target;
            this.method = method;
            this.args = extractArgs(method, args);
            this.onClass = onClass;
        }

        private @Nullable Object[] extractArgs(Method method, @Nullable Object[] args) {
            if (!method.isVarArgs()) {
                return args;
            }
            Object[] varArgs = ObjectUtils.toObjectArray(args[args.length - 1]);
            Object[] combinedArgs = new Object[args.length - 1 + varArgs.length];
            System.arraycopy(args, 0, combinedArgs, 0, args.length - 1);
            System.arraycopy(varArgs, 0, combinedArgs, args.length - 1, varArgs.length);
            return combinedArgs;
        }

        protected boolean isConditionPass() {
            if (conditionPassing == null) {
                String conditionExpression = this.metadata.attribute.getCondition();
                if (StringUtils.hasText(conditionExpression)) {
                    EvaluationContext evaluationContext = createEvaluationContext(this.metadata.attribute.getClass(), onClass);
                    this.conditionPassing = evaluator.condition(conditionExpression, this.metadata.classOrMethodKey, evaluationContext);
                }
                else {
                    this.conditionPassing = true;
                }
            }
            return this.conditionPassing;
        }

        private EvaluationContext createEvaluationContext(Class<? extends PermissionControlAttribute> attrType, boolean onClass) {
            return onClass ? evaluator.createStandardEvaluationContext(attrType, target, this.metadata.targetClass) : evaluator.createMethodEvaluationContext(attrType, this.metadata.method, args, target, this.metadata.targetClass, this.metadata.targetMethod);
        }
    }


    private class PermissionControlContexts {

        private final Map<Class<? extends PermissionControlAttribute>, PermissionControlContext> accessControlContexts;

        private final Map<Class<? extends PermissionControlAttribute>, PermissionControlContext> dataPermissionContexts;

        public PermissionControlContexts(Collection<PermissionControlAttribute> attrs, Object target, Method method, Class<?> targetClass, @Nullable Object[] args, boolean onClass) {
            this.accessControlContexts = new LinkedHashMap<>(1);
            this.dataPermissionContexts = new LinkedHashMap<>(1);
            for (PermissionControlAttribute attr : attrs) {
                PermissionControlContext context = onClass ? getPermissionControlContext(attr, target, method, targetClass, args, true) : getPermissionControlContext(attr, target, method, targetClass, args, false);
                if (attr instanceof DataPermissionControlAttribute) {
                    this.dataPermissionContexts.put(attr.getClass(), context);
                }
                else {
                    this.accessControlContexts.put(attr.getClass(), context);
                }
            }
        }

        public boolean isRequireDataPermissionControl() {
            return this.dataPermissionContexts.isEmpty();
        }

        public Collection<PermissionControlContext> getAccessControlContexts() {
            return this.accessControlContexts.values();
        }

        public Collection<PermissionControlContext> getDataPermissionContexts() {
            return this.dataPermissionContexts.values();
        }
    }

    protected PermissionControlContext getPermissionControlContext(PermissionControlAttribute permissionControlAttribute, Object target, Method method, Class<?> targetClass, @Nullable Object[] args, boolean onClass) {
        PermissionControlAttributeMetadata metadata = onClass ? getPermissionControlAttributeMetadata(permissionControlAttribute, null, targetClass) : getPermissionControlAttributeMetadata(permissionControlAttribute, method, targetClass);
        return new PermissionControlContext(metadata, target, method, args, onClass);
    }

    protected PermissionControlAttributeMetadata getPermissionControlAttributeMetadata(PermissionControlAttribute permissionControlAttribute, @Nullable Method method, Class<?> targetClass) {
        PermissionControlAttributeCacheKey cacheKey = method == null ? new PermissionControlAttributeCacheKey(permissionControlAttribute, targetClass) : new PermissionControlAttributeCacheKey(permissionControlAttribute, method, targetClass);
        PermissionControlAttributeMetadata metadata = this.metadataCache.get(cacheKey);
        if (metadata == null) {
            metadata = new PermissionControlAttributeMetadata(permissionControlAttribute, targetClass, method);
            this.metadataCache.put(cacheKey, metadata);
        }
        return metadata;
    }

    protected void clearMetadataCache() {
        this.metadataCache.clear();
        this.evaluator.clear();
    }
}
