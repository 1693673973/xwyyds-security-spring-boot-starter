package com.xwyyds.annotation1;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@FunctionPermission
public @interface RequiresRoles {

    @AliasFor("hasRole")
    String value() default "";

    @AliasFor("value")
    String hasRole() default "";

    String[] any() default {};

    String[] all() default {};

}


