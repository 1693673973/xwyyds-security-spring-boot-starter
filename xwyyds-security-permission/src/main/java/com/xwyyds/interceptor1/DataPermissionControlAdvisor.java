package com.xwyyds.interceptor1;

import org.springframework.aop.ClassFilter;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractBeanFactoryPointcutAdvisor;

public class DataPermissionControlAdvisor extends AbstractBeanFactoryPointcutAdvisor {

    private final DataPermissionControlPointcut pointcut = new DataPermissionControlPointcut();

    public void setDataPermissionControlInfoSource(DataPermissionControlInfoSource source) {
        this.pointcut.setDataPermissionControlInfoSource(source);
    }

    public void setClassFilter(ClassFilter classFilter) {
        this.pointcut.setClassFilter(classFilter);
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }
}
