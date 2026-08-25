package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;

public abstract class AccessControlAspectSupport implements BeanFactoryAware, InitializingBean {

    private @Nullable BeanFactory beanFactory;

    private @Nullable AccessControlAttributeSource accessControlAttributeSource;

    @Override
    public void setBeanFactory(@Nullable BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    protected final @Nullable BeanFactory getBeanFactory() {
        return this.beanFactory;
    }

    public @Nullable AccessControlAttributeSource getAccessControlAttributeSource(){
        return this.accessControlAttributeSource;
    }

    public void setAccessControlAttributeSource(@Nullable AccessControlAttributeSource accessControlAttributeSource) {
        this.accessControlAttributeSource = accessControlAttributeSource;
    }

    @Override
    public void afterPropertiesSet() throws Exception {

    }
}
