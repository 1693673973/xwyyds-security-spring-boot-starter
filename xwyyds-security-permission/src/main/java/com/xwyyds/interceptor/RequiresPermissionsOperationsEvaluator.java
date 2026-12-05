package com.xwyyds.interceptor;

import com.xwyyds.Authentication;


public class RequiresPermissionsOperationsEvaluator {

    public boolean hasPermission(Authentication authentication, String permission) {
        return false;
    }

    public boolean hasAnyPermission(Authentication authentication, String... permissions) {
        return false;
    }

    public boolean hasAllPermission(Authentication authentication, String... permissions) {
        return false;
    }
}
