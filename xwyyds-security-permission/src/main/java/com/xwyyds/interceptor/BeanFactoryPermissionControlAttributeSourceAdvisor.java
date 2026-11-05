package com.xwyyds.interceptor;

import org.springframework.aop.ClassFilter;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractBeanFactoryPointcutAdvisor;

public class BeanFactoryPermissionControlAttributeSourceAdvisor extends AbstractBeanFactoryPointcutAdvisor {

    private final PermissionControlAttributeSourcePointcut pointcut = new PermissionControlAttributeSourcePointcut();

    public void setPermissionControlAttributeSource(PermissionControlAttributeSource pcAttrSource) {
        this.pointcut.setPermissionControlAttributeSource(pcAttrSource);
    }

    public void setClassFilter(ClassFilter classFilter) {
        this.pointcut.setClassFilter(classFilter);
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }
}
