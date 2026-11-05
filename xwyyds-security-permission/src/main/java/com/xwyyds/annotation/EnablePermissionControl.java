package com.xwyyds.annotation;

import org.springframework.context.annotation.AdviceMode;
import org.springframework.core.Ordered;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnablePermissionControl {

    boolean proxyTargetClass() default false;

    AdviceMode mode() default AdviceMode.PROXY;

    int order() default Ordered.HIGHEST_PRECEDENCE;
}
