package com.xwyyds;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(MybatisPlusInterceptor.class)
public class DataPermissionConfig {

    @Bean
    public MybatisPlusInterceptorPostProcessor mybatisPlusInterceptorPostProcessor() {
        return new MybatisPlusInterceptorPostProcessor();
    }
}
