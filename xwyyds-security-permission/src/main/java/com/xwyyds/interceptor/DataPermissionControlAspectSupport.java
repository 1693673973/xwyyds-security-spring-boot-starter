package com.xwyyds.interceptor;

import com.xwyyds.Action;
import com.xwyyds.Actions;
import com.xwyyds.Permission;
import com.xwyyds.PermissionRepository;
import com.xwyyds.scope.Scope;
import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;

import java.lang.reflect.Method;
import java.util.Collection;

public class DataPermissionAspectSupport implements BeanFactoryAware, InitializingBean {

    private @Nullable BeanFactory beanFactory;

    private @Nullable DataPermissionControlInfoSource dataPermissionControlInfoSource;

    private @Nullable DataPermissionContext context;

    public @Nullable BeanFactory getBeanFactory() {
        return beanFactory;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    public @Nullable DataPermissionControlInfoSource getDataPermissionSource() {
        return dataPermissionControlInfoSource;
    }

    public void setDataPermissionSource(@Nullable DataPermissionControlInfoSource dataPermissionControlInfoSource) {
        this.dataPermissionControlInfoSource = dataPermissionControlInfoSource;
    }

    @Override
    public void afterPropertiesSet() throws Exception {

    }


    protected @Nullable Object invokeWithinDataPermission(Method method, @Nullable Class<?> targetClass, final MethodInvocation invocation) throws Throwable {
        DataPermissionControlInfoSource dataPermissionControlInfoSource = getDataPermissionSource();
        DataPermissionControlInfo dataPermissionControlInfo = dataPermissionControlInfoSource.getDataPermissionControlInfo(method, targetClass);
//        DataPermissionControl.ResourceType resourceType = dataPermissionInfo.resourceType();
        Object proceed = null;
//        String resource = dataPermissionInfo.resource();
//        if (resourceType == DataPermissionControl.ResourceType.AGGREGATE) {
//            //做一些处理
//            proceed = invocation.proceed();
//            //处理返回值
//            processAggregate(proceed,getScope(getPermissions(resource),getAction(method, targetClass)));
//        }
//        else if (resourceType == DataPermissionControl.ResourceType.REMOTE) {
//            //前置处理
//            context.setResourceName(resource);
//            context.setScope(getScope(getPermissions(resource), getAction(method, targetClass)));
//            proceed = invocation.proceed();
//            context.clear();
//        }
        return proceed;
    }

    private Action getAction(Method method, Class<?> targetClass) {
        return Action.READ;
    }

    private Collection<Permission> getPermissions(String resourceName) {
        PermissionRepository permissionRepository = this.beanFactory.getBean(PermissionRepository.class);
        Collection<Permission> permissions = permissionRepository.getPermissions(1, resourceName);
        return permissions;
    }

    private @Nullable Scope getScope(Collection<Permission> permissions, Action action) {
        for (Permission permission : permissions) {
            if (permission.getActions().contains(action)) {
                return ((com.xwyyds.DataPermission) permission).getScope();
            }
        }
        return null;
    }

    private Object processAggregate(Object aggregate,Scope scope){

        return aggregate;
    }

    public static class Context implements DataPermissionContext {

        private String resourceName;

        private Actions actions;

        private @Nullable Scope scope;

        @Override
        public String getResourceName() {
            return "";
        }

        @Override
        public void setResourceName(String resourceName) {

        }

        @Override
        public Scope getScope() {
            return null;
        }

        @Override
        public void setScope(Scope scope) {

        }

        @Override
        public void clear() {
            this.actions = null;
            this.resourceName = null;
            this.scope = null;
        }
    }

}
