package com.xwyyds.annotation1;

import java.lang.annotation.*;

/**
 * 启用全局数据权限
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnableGlobalDataPermission {
}
