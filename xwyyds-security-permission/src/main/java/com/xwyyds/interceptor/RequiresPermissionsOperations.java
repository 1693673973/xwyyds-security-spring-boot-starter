package com.xwyyds.interceptor;

public interface RequiresPermissionsOperations {

    boolean hasPermission(String permission);

    boolean hasAnyPermission(String... permissions);

    boolean hasAllPermission(String... permissions);
}
