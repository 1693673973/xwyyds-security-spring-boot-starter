package com.xwyyds.annotation1;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RequiresPermissions
public @interface RequiresDataPermission {

    FunctionPermission[] requires();

    DataPermission[] dataPermission();
}
