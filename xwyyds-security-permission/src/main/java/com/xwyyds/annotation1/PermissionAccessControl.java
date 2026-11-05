package com.xwyyds.annotation1;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@AccessControl
public @interface PermissionAccessControl {

    @AliasFor("hasPermissions")
    String[] value() default {};

    @AliasFor("value")
    String[] hasPermissions() default {};

    Logical mode() default Logical.AND;
}
