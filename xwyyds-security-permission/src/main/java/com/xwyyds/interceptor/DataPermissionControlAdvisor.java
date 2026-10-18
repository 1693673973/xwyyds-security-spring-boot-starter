package com.xwyyds.interceptor;

import org.springframework.aop.ClassFilter;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractBeanFactoryPointcutAdvisor;

public class DataPermissionControlInfoSourceAdvisor extends AbstractBeanFactoryPointcutAdvisor {

    private final DataPermissionControlInfoSourcePointcut pointcut = new DataPermissionControlInfoSourcePointcut();

    public void setDataPermissionInfoSource(DataPermissionControlInfoSource source) {
        this.pointcut.setDataPermissionInfoSource(source);
    }

    public void setClassFilter(ClassFilter classFilter) {
        this.pointcut.setClassFilter(classFilter);
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }
}
