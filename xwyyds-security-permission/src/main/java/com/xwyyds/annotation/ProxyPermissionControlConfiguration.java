package com.xwyyds.annotation;

import com.xwyyds.interceptor.AnnotationPermissionControlAttributeSource;
import com.xwyyds.interceptor.BeanFactoryPermissionControlAttributeSourceAdvisor;
import com.xwyyds.interceptor.PermissionControlAttributeSource;
import com.xwyyds.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class ProxyPermissionControlConfiguration extends AbstractPermissionControlConfiguration{

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public BeanFactoryPermissionControlAttributeSourceAdvisor permissionControlAttributeSourceAdvisor(
            PermissionControlAttributeSource permissionControlAttributeSource,
            PermissionInterceptor interceptor){
        BeanFactoryPermissionControlAttributeSourceAdvisor advisor = new BeanFactoryPermissionControlAttributeSourceAdvisor();
        advisor.setPermissionControlAttributeSource(permissionControlAttributeSource);
        advisor.setAdvice(interceptor);
        advisor.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return advisor;
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public PermissionControlAttributeSource permissionControlAttributeSource() {
        return new AnnotationPermissionControlAttributeSource();
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public PermissionInterceptor permissionInterceptor(PermissionControlAttributeSource permissionControlAttributeSource) {
        PermissionInterceptor interceptor = new PermissionInterceptor();
        interceptor.setPermissionControlAttributeSource(permissionControlAttributeSource);
        return interceptor;
    }


}
