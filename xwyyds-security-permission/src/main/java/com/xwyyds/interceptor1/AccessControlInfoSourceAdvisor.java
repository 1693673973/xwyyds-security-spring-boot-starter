package com.xwyyds.interceptor1;

import org.springframework.aop.ClassFilter;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractBeanFactoryPointcutAdvisor;

public class AccessControlInfoSourceAdvisor extends AbstractBeanFactoryPointcutAdvisor {

    private final AccessControlInfoSourcePointcut pointcut = new AccessControlInfoSourcePointcut();

    public void setAccessControlInfoSource(AccessControlInfoSource accessControlInfoSource) {
        this.pointcut.setAccessControlInfoSource(accessControlInfoSource);
    }

    public void setClassFilter(ClassFilter classFilter) {
        this.pointcut.setClassFilter(classFilter);
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }
}
