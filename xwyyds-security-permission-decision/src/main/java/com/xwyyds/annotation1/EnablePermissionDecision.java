package com.xwyyds.annotation1;

import java.lang.annotation.*;

/**
 * 开启鉴权
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnablePermissionDecision {
}
