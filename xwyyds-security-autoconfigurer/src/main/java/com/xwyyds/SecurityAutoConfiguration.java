package com.xwyyds;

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

//    @Configuration(proxyBeanMethods = false)
//    @ConditionalOnProperty(value = "com.xwyyds.security.access-control.enabled", havingValue = "true", matchIfMissing = true)
//    public static class AccessControlConfiguration {
//
//        @Bean
//        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
//        public AccessControlInfoSource accessControlAttributeSource() {
//            return new AnnotationAccessControlInfoSource();
//        }
//
//        @Bean
//        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
//        public Advisor accessControlAdvisor(AccessControlInfoSource accessControlInfoSource, AccessControlInterceptor accessControlInterceptor) {
//            AccessControlInfoSourceAdvisor advisor = new AccessControlInfoSourceAdvisor();
//            advisor.setAccessControlInfoSource(accessControlInfoSource);
//            advisor.setAdvice(accessControlInterceptor);
//            advisor.setOrder(Ordered.HIGHEST_PRECEDENCE);
//            return advisor;
//        }
//
//        @Bean
//        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
//        public AccessControlInterceptor accessControlInterceptor(AccessControlInfoSource accessControlInfoSource) {
//            AccessControlInterceptor interceptor = new AccessControlInterceptor();
//            interceptor.setAccessControlInfoSource(accessControlInfoSource);
//            return interceptor;
//        }
//
//    }
//
//    @Configuration(proxyBeanMethods = false)
//    public static class DataPermissionControlConfiguration {
//
//        @Bean
//        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
//        public DataPermissionControlInfoSource dataPermissionControlInfoSource() {
//            return new AnnotationDataPermissionControlInfoSource();
//        }
//
//        @Bean
//        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
//        public DataPermissionControlInterceptor dataPermissionControlInterceptor(DataPermissionControlInfoSource dataPermissionControlInfoSource) {
//            DataPermissionControlInterceptor interceptor = new DataPermissionControlInterceptor();
//            interceptor.setDataPermissionControlInfoSource(dataPermissionControlInfoSource);
//            return interceptor;
//        }
//
//        @Bean
//        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
//        public DataPermissionControlAdvisor dataPermissionControlAdvisor(DataPermissionControlInfoSource dataPermissionControlInfoSource, DataPermissionControlInterceptor dataPermissionControlInterceptor) {
//            DataPermissionControlAdvisor advisor = new DataPermissionControlAdvisor();
//            advisor.setDataPermissionControlInfoSource(dataPermissionControlInfoSource);
//            advisor.setAdvice(dataPermissionControlInterceptor);
//            return advisor;
//        }
//    }


}


