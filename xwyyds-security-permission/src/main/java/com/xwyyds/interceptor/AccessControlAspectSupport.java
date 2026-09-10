package com.xwyyds.interceptor;

import com.xwyyds.*;
import com.xwyyds.scope.Scope;
import com.xwyyds.scope.converters.StandardTypeConverter;
import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.parse.ScopeExpression;
import com.xwyyds.scope.parse.ScopeExpressionParser;
import com.xwyyds.scope.parse.ScopeParserContext;
import com.xwyyds.scope.standard.InternalScopeExpressionParser;
import com.xwyyds.scope.support.MappedResourceAttributes;
import com.xwyyds.scope.support.StandardScopeExtractorContext;
import com.xwyyds.scope.support.StandardScopeParserContext;
import com.xwyyds.support.GenericPermission;
import com.xwyyds.support.PermissionActions;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;

public abstract class AccessControlAspectSupport implements BeanFactoryAware, InitializingBean {

    private @Nullable BeanFactory beanFactory;

    private @Nullable AccessControlInfoSource accessControlInfoSource;

    private @Nullable AccessControlInfoEvaluatorHandler evaluatorHandler;

    @Override
    public void setBeanFactory(@Nullable BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    protected final @Nullable BeanFactory getBeanFactory() {
        return this.beanFactory;
    }

    public @Nullable AccessControlInfoSource getAccessControlInfoSource() {
        return accessControlInfoSource;
    }

    public void setAccessControlInfoSource(@Nullable AccessControlInfoSource accessControlInfoSource) {
        this.accessControlInfoSource = accessControlInfoSource;
    }

    public @Nullable AccessControlInfoEvaluatorHandler getEvaluatorHandler() {
        return evaluatorHandler;
    }

    public void setAccessControlEvaluatorHandler(@Nullable AccessControlInfoEvaluatorHandler evaluatorHandler) {
        this.evaluatorHandler = evaluatorHandler;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (this.beanFactory == null) {
            throw new IllegalStateException("beanFactory uninitialized");
        }
        if (this.accessControlInfoSource == null) {
            throw new IllegalStateException("accessControlInfoSource uninitialized");
        }
        if (this.evaluatorHandler == null) {
            initialEvaluatorHandler();
        }
    }

    protected void initialEvaluatorHandler() {
        AccessControlInfoEvaluatorHandler evaluatorHandler = new AccessControlInfoEvaluatorHandler();
        RoleRepository roleRepository = this.beanFactory.getBean(RoleRepository.class);
        Assert.notNull(roleRepository,"没有找到RoleRepository实现类");
        RoledAccessControlInfoEvaluator roledAccessControlInfoEvaluator = new RoledAccessControlInfoEvaluator(roleRepository);
        evaluatorHandler.add(roledAccessControlInfoEvaluator);

        PermissionRepository permissionRepository = this.beanFactory.getBean(PermissionRepository.class);
        Assert.notNull(permissionRepository,"没有找到PermissionRepository实现类");
        evaluatorHandler.add(new PermissionAccessControlInfoEvaluator(permissionRepository, new PermissionExpressionResolverImpl()));

        this.evaluatorHandler = evaluatorHandler;
    }

    protected void doAccessControl(Method method, @Nullable Class<?> targetClass) throws AccessControlException {
        final Collection<AccessControlInfo> acInfos = this.accessControlInfoSource.getAccessControlInfos(method, targetClass);
        for (AccessControlInfo accessControlInfo : acInfos) {
            this.evaluatorHandler.evaluate(accessControlInfo);
        }
    }

    private final class PermissionExpressionResolverImpl implements PermissionExpressionResolver {

        @Override
        public Permission resolve(String permissionExpression) {
            String[] permissionDetails = permissionExpression.split(PermissionExpressionResolver.DEFAULT_EXPRESSION_SEPARATOR);
            String resourceName = permissionDetails[0];
            String actionsExpression = permissionDetails[1];
            @Nullable String scopeExpression = permissionDetails.length > 2 ? permissionDetails[2] : null;

            ResourceRepository resourceRepository = beanFactory.getBean(ResourceRepository.class);
            Assert.notNull(resourceRepository,"没有找到ResourceRepository实现类");
            PermissionResource resource = resourceRepository.get(resourceName);

            Actions actions = PermissionActions.of(actionsExpression.split(PermissionExpressionResolver.DEFAULT_ACTIONS_SEPARATOR));

            if (scopeExpression == null) {
                return new GenericPermission(resource, actions, null);
            }
            else {
                ScopeParserContext parserContext = new StandardScopeParserContext();
                parserContext.setResourceAttributes(new MappedResourceAttributes(Map.of("id", new ResourceAttribute("id", Integer.class))));

                ScopeExpressionParser scopeExpressionParser = new InternalScopeExpressionParser();
                ScopeExpression parsedScopeExpression = scopeExpressionParser.parseExpression(scopeExpression, parserContext);

                StandardScopeExtractorContext scopeExtractorContext = new StandardScopeExtractorContext();
                scopeExtractorContext.setTypeConverter(new StandardTypeConverter());
                Scope scope = parsedScopeExpression.getScope(scopeExtractorContext);
                return new GenericPermission(resource, actions, scope);
            }
        }
    }
}
