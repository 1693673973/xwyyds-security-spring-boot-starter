package com.xwyyds.annotation;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
//@RequiresPermissions
public @interface RequiresWrite {

    @AliasFor("resource")
    String value() default "";

    @AliasFor("value")
    String resource() default "";

//    @AliasFor(annotation = RequiresPermissions.class, attribute = "condition")
    String condition() default "";
}
