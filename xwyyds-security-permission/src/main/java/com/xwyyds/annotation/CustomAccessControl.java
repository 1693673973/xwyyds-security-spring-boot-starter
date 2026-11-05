package com.xwyyds.annotation;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AccessControl("hasRole('ADMIN')")
public @interface CustomAccessControl {//通过组合注解的方式进行扩展


}
