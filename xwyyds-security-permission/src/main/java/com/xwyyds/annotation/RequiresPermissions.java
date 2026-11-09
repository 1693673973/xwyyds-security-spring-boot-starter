package com.xwyyds.annotation;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
//@AccessControl
public @interface RequiresPermissions {

    @AliasFor("hasPermission")
    String value() default "";

    @AliasFor("value")
    String hasPermission() default "";

    String[] any() default {};

    String[] all() default {};

    String condition() default "";
}
