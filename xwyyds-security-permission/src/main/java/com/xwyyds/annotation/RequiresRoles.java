package com.xwyyds.annotation;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
//@AccessControl
public @interface RequiresRoles {

    @AliasFor("hasRole")
    String value() default "";

    @AliasFor("value")
    String hasRole() default "";

    String[] any() default {};

    String[] all() default {};

    String condition() default "";
}


