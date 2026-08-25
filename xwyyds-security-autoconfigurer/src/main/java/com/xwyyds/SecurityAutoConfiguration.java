package com.xwyyds;

import com.xwyyds.interceptor.AccessControlAttributeSourceAdvisor;
import com.xwyyds.interceptor.AccessControlInterceptor;
import com.xwyyds.interceptor.AccessControlAttributeSource;
import com.xwyyds.interceptor.AnnotationAccessControlAttributeSource;
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Role;
import org.springframework.core.Ordered;

@EnableAspectJAutoProxy
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({AuthenticationProperties.class})//将SecurityProperties注入到容器
public class SecurityAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(value = "com.xwyyds.security.access-control.enabled", havingValue = "true", matchIfMissing = true)
    public static class AccessControlConfiguration {

        @Bean
        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
        public AccessControlAttributeSource accessControlAttributeSource() {
            return new AnnotationAccessControlAttributeSource();
        }

        @Bean
        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
        public Advisor accessControlAdvisor(AccessControlAttributeSource accessControlAttributeSource, AccessControlInterceptor accessControlInterceptor) {
            AccessControlAttributeSourceAdvisor advisor = new AccessControlAttributeSourceAdvisor();
            advisor.setAccessControlAttributeSource(accessControlAttributeSource);
            advisor.setAdvice(accessControlInterceptor);
            advisor.setOrder(Ordered.HIGHEST_PRECEDENCE);
            return advisor;
        }

        @Bean
        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
        public AccessControlInterceptor accessControlInterceptor(AccessControlAttributeSource accessControlAttributeSource) {
            AccessControlInterceptor interceptor = new AccessControlInterceptor();
            interceptor.setAccessControlAttributeSource(accessControlAttributeSource);
            return interceptor;
        }

    }


}


