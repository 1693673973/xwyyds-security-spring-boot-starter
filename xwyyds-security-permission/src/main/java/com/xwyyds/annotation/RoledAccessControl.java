package com.xwyyds.annotation;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@AccessControl
public @interface RoledAccessControl {

    @AliasFor("hasRoles")
    String[] value() default {};

    @AliasFor("value")
    String[] hasRoles() default {};

    Logical mode() default Logical.OR;
}
