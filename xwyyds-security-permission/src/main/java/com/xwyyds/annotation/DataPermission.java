package com.xwyyds.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {

    boolean enabled() default true;

    Mode mode() default Mode.RETURN_VALUE;

    enum Mode {
        AUTO,
        RETURN_VALUE,
        SQL_WHERE
    }
}
