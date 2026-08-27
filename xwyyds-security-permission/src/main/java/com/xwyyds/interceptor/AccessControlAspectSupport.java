package com.xwyyds.interceptor;

import com.xwyyds.*;
import com.xwyyds.PermissionRepository;
import com.xwyyds.ResourceRepository;
import com.xwyyds.RoleRepository;
import com.xwyyds.scope.Scope;
import com.xwyyds.scope.converters.StandardTypeConverter;
import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.parse.ScopeExpressionParser;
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

import java.util.Collection;
import java.util.Map;

public abstract class AccessControlAspectSupport implements BeanFactoryAware, InitializingBean {

    private @Nullable BeanFactory beanFactory;

    private @Nullable AccessControlInfoSource accessControlInfoSource;

    private @Nullable AccessControlManager accessControlManager;

    @Override
    public void setBeanFactory(@Nullable BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    protected final @Nullable BeanFactory getBeanFactory() {
        return this.beanFactory;
    }

    public @Nullable AccessControlInfoSource getAccessControlInfoSource() {
        return this.accessControlInfoSource;
    }

    public void setAccessControlInfoSource(@Nullable AccessControlInfoSource accessControlInfoSource) {
        this.accessControlInfoSource = accessControlInfoSource;
    }

    public @Nullable AccessControlManager getAccessControlManager() {
        return accessControlManager;
    }

    public void setAccessControlManager(@Nullable AccessControlManager accessControlManager) {
        this.accessControlManager = accessControlManager;
    }

    @Override
    public void afterPropertiesSet() throws Exception {

    }


    void check(AccessControlInfo accessControlInfo) {
        if (accessControlInfo instanceof RoledAccessControlInfo roledAccessControlInfo) {
            checkRole(roledAccessControlInfo);
        }
        else if (accessControlInfo instanceof PermissionAccessControlInfo permissionAccessControlInfo) {
            checkPermission(permissionAccessControlInfo);
        }
    }

    void checkRole(RoledAccessControlInfo roledAccessControlInfo) {
        RoleRepository roleRepository = this.beanFactory.getBean(RoleRepository.class);
        if (!roleRepository.contains(getUserId(), roledAccessControlInfo.requiredRoleNames()))
            throw new AccessControlException("您的角色权限不足");
        else System.out.println("角色权限检测通过");
    }

    void checkPermission(PermissionAccessControlInfo permissionAccessControlInfo) {
        PermissionRepository permissionRepository = this.beanFactory.getBean(PermissionRepository.class);
        Collection<Permission> permissions = permissionRepository.getPermissions(getUserId(), permissionAccessControlInfo.getResourceName());
        PermissionExpressionResolver resolver = this::resolvePermissionExpression;
        Permission resolved = resolver.resolve(permissionAccessControlInfo.requiredPermission());
        boolean hasPermission = false;
        for (Permission permission : permissions) {
            if (permission.includes(resolved)) {
                hasPermission = true;
            }
        }
        if (!hasPermission)
            throw new AccessControlException("您没有足够的权限");
        else System.out.println("权限检测通过");
    }

    private long getUserId() {
        return 1;
    }

    Permission resolvePermissionExpression(String permissionExpression) {
        String[] split = permissionExpression.split(PermissionExpressionResolver.DEFAULT_EXPRESSION_SEPARATOR);
        ResourceRepository resourceRepository = this.beanFactory.getBean(ResourceRepository.class);
        PermissionResource permissionResource = resourceRepository.get(split[0]);

        Actions actions = PermissionActions.of(split[1].split(","));

        StandardScopeParserContext parserContext = new StandardScopeParserContext();
        parserContext.setResourceAttributes(new MappedResourceAttributes(Map.of("id", new ResourceAttribute("id", Integer.class))));

        Scope scope = null;
        if (split.length > 2) {
            ScopeExpressionParser scopeExpressionParser = new InternalScopeExpressionParser();
            StandardScopeExtractorContext context = new StandardScopeExtractorContext();
            context.setTypeConverter(new StandardTypeConverter());
            scope = scopeExpressionParser.parseExpression(split[2], parserContext).getScope(context);
        }
        Permission permission = new GenericPermission(permissionResource, actions, scope);
        return Permission.PERMIT_ALL;
    }
}
