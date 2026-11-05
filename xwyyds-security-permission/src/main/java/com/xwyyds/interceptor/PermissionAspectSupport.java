package com.xwyyds.interceptor;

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
import org.springframework.util.Assert;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class PermissionAspectSupport implements BeanFactoryAware, InitializingBean {

    protected final Log logger = LogFactory.getLog(getClass());

    private final Map<PermissionControlAttributeKey, PermissionControlAttributeMetadata> metadataCache = new ConcurrentHashMap<>(1024);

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

    //提供一套权限控制的模板
    protected @Nullable Object execute(Object target, Method method, @Nullable Object[] args, final InvocationCallback invocation) {
        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(target);
        PermissionControlAttributeSource permissionControlAttributeSource = getPermissionControlAttributeSource();
        if (permissionControlAttributeSource != null) {
            if (permissionControlAttributeSource.hasPermissionControlAttributes(targetClass)) {
                //执行类级别的权限控制
            }
            if (permissionControlAttributeSource.hasPermissionControlAttributes(method, targetClass)) {
                //执行方法级别的权限控制
            }
        }
        return null;
    }

    @FunctionalInterface
    protected interface InvocationCallback {
        @Nullable Object invoke() throws Throwable;
    }

    private static class PermissionControlAttributeKey implements Comparable<PermissionControlAttributeKey> {

        private final PermissionControlAttribute permissionControlAttribute;

        private final AnnotatedElementKey annotatedElementKey;

        public PermissionControlAttributeKey(PermissionControlAttribute permissionControlAttribute, Class<?> targetClass) {
            this.permissionControlAttribute = permissionControlAttribute;
            this.annotatedElementKey = new AnnotatedElementKey(targetClass, targetClass);
        }

        public PermissionControlAttributeKey(PermissionControlAttribute permissionControlAttribute, Method method, @Nullable Class<?> targetClass) {
            this.permissionControlAttribute = permissionControlAttribute;
            this.annotatedElementKey = new AnnotatedElementKey(method, targetClass);
        }

        @Override
        public boolean equals(@Nullable Object other) {
            return this == other || (other instanceof PermissionControlAttributeKey that &&
                    this.permissionControlAttribute.equals(that.permissionControlAttribute) &&
                    this.annotatedElementKey.equals(that.annotatedElementKey));
        }

        @Override
        public int hashCode() {
            return this.permissionControlAttribute.hashCode() * 31 + this.annotatedElementKey.hashCode();
        }

        @Override
        public int compareTo(PermissionControlAttributeKey other) {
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
            this.classOrMethodKey = method != null ? new AnnotatedElementKey(targetMethod, targetClass) : new AnnotatedElementKey(targetClass, targetClass);
        }
    }

    protected static class PermissionControlContext {

        private final PermissionControlAttributeMetadata metadata;

        private final Object target;

        private final @Nullable Object[] args;

        private @Nullable Boolean conditionPassing;

        protected PermissionControlContext(PermissionControlAttributeMetadata metadata, Object target, @Nullable Object[] args) {
            this.metadata = metadata;
            this.target = target;
            this.args = extractArgs(metadata.method, args);//需要去代理对象对应的方法中提取运行时参数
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
    }

    private static class PermissionControlContexts {

        private final MultiValueMap<Class<? extends PermissionControlAttribute>, PermissionControlContext> contexts;

        public PermissionControlContexts(Collection<PermissionControlAttribute> attrs, Object target,
                                         Method method, Class<?> targetClass, @Nullable Object[] args) {
            this.contexts = new LinkedMultiValueMap<>(attrs.size());

        }

    }
}
