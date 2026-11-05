package com.xwyyds.interceptor1;

import com.xwyyds.Action;
import com.xwyyds.Permission;
import com.xwyyds.PermissionRepository;
import com.xwyyds.annotation1.DataPermissionControl;
import com.xwyyds.scope.Scope;
import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

import java.lang.reflect.Method;
import java.util.Collection;

public class DataPermissionControlAspectSupport implements BeanFactoryAware, InitializingBean {

    private static final Logger logger = LoggerFactory.getLogger(DataPermissionControlAspectSupport.class);

    private @Nullable BeanFactory beanFactory;

    private @Nullable DataPermissionControlInfoSource dataPermissionControlInfoSource;

    public @Nullable BeanFactory getBeanFactory() {
        return this.beanFactory;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    public @Nullable DataPermissionControlInfoSource getDataPermissionControlInfoSource() {
        return this.dataPermissionControlInfoSource;
    }

    public void setDataPermissionControlInfoSource(@Nullable DataPermissionControlInfoSource dataPermissionControlInfoSource) {
        this.dataPermissionControlInfoSource = dataPermissionControlInfoSource;
    }

    @Override
    public void afterPropertiesSet() {
        Assert.notNull(this.beanFactory, "BeanFactory must not be null!");
        Assert.notNull(this.dataPermissionControlInfoSource, "DataPermissionControlInfoSource must not be null!");
    }


    protected @Nullable Object invokeWithinDataPermissionControl(Method method, @Nullable Class<?> targetClass, final MethodInvocation invocation) throws Throwable {
        DataPermissionControlInfo dataPermissionControlInfo = this.dataPermissionControlInfoSource.getDataPermissionControlInfo(method, targetClass);
        DataPermissionControl.Mode mode = dataPermissionControlInfo.mode();
        Object result = null;
        if (mode == DataPermissionControl.Mode.SOURCE) {
            //将权限信息放入上下文中，交给下游自行处理，最优方案
            result = invocation.proceed();
        }
        else if (mode == DataPermissionControl.Mode.RETURN_VALUE) {
            result = invocation.proceed();
            result = processReturnValue(result);//可以设计一个可以根据作用域对方法返回结果进行权限控制的对象
        }
        System.out.println("对"+targetClass.getName()+":"+method.getName()+"进行数据权限控制中...");
        System.out.println("当前模式为：" + mode.name());
        return result;
    }



    private Object processReturnValue(Object value){
        return value;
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


}
