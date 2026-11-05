package com.xwyyds.annotation1;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
@PermissionCondition
public @interface DataPermission {

    @AliasFor("resource")
    String value() default "";

    @AliasFor("value")
    String resource() default "";

    String[] actions() default {};

    @AliasFor(annotation = PermissionCondition.class, attribute = "value")
    String condition() default "";

}
