package com.xwyyds.annotation;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
@AccessControl
public @interface DepartmentIn {

    String[] value() default {};
}
