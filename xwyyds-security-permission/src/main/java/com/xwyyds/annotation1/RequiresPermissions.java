package com.xwyyds.annotation1;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@FunctionPermission
public @interface RequiresPermissions {

    @AliasFor("hasPermission")
    String value() default "";

    @AliasFor("value")
    String hasPermission() default "";

    String[] any() default {};

    String[] all() default {};

}
