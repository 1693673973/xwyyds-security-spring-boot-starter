package com.xwyyds;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import com.xwyyds.interceptor1.DataPermissionControlContext;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.config.BeanPostProcessor;

public class MybatisPlusInterceptorPostProcessor implements BeanPostProcessor, BeanFactoryAware {

    private BeanFactory beanFactory;

    @Override
    public @Nullable Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof MybatisPlusInterceptor mybatisPlusInterceptor) {
            MybatisPlusDataPermissionHandler mybatisPlusDataPermissionHandler = new MybatisPlusDataPermissionHandler();
            DataPermissionControlContext dataPermissionControlContext = this.beanFactory.getBean(DataPermissionControlContext.class);
            mybatisPlusDataPermissionHandler.setContext(dataPermissionControlContext);

            DataPermissionInterceptor dataPermissionInterceptor = new DataPermissionInterceptor(mybatisPlusDataPermissionHandler);
            mybatisPlusInterceptor.addInnerInterceptor(dataPermissionInterceptor);
        }
        return bean;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }
}
