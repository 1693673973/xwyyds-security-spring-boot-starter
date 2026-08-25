package com.xwyyds.interceptor;

import org.springframework.aop.ClassFilter;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractBeanFactoryPointcutAdvisor;

public class AccessControlAttributeSourceAdvisor extends AbstractBeanFactoryPointcutAdvisor {

    private final AccessControlAttributeSourcePointcut pointcut = new AccessControlAttributeSourcePointcut();

    public void setAccessControlAttributeSource(AccessControlAttributeSource accessControlAttributeSource) {
        this.pointcut.setAccessControlAttributeSource(accessControlAttributeSource);
    }

    public void setClassFilter(ClassFilter classFilter) {
        this.pointcut.setClassFilter(classFilter);
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }
}
