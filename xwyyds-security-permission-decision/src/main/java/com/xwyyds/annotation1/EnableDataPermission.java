package com.xwyyds.annotation1;

import java.lang.annotation.*;

/**
 * 启用当前类或方法的数据权限控制
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnableDataPermission {
}
