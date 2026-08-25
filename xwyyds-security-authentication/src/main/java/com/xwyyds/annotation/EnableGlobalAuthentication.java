package com.xwyyds.annotation;

import com.xwyyds.config.AuthenticationConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented

@Import(AuthenticationConfiguration.class)
public @interface EnableGlobalAuthentication {

}
