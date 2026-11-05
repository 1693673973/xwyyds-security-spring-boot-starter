package com.xwyyds.interceptor1;

import com.xwyyds.PermissionExpressionResolver;
import com.xwyyds.annotation1.Logical;
import com.xwyyds.annotation1.PermissionAccessControl;
import org.springframework.util.Assert;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.Set;

public record PermissionAccessControlInfo(Set<String> requiredPermissions, Logical mode) implements AccessControlInfo {

    public PermissionAccessControlInfo(Set<String> requiredPermissions, Logical mode) {
        Assert.notNull(requiredPermissions, "Required permissions must be not null");
        Assert.notNull(mode, "Access control mode must be not null");
        validate(requiredPermissions);
        this.requiredPermissions = Collections.unmodifiableSet(requiredPermissions);
        this.mode = mode;
    }

    @Override
    public Class<? extends Annotation> accessControlType() {
        return PermissionAccessControl.class;
    }

    private void validate(Set<String> requiredPermissions) {

    }

    public String getResourceName() {
        String[] array = requiredPermissions.toArray(new String[0]);
        return array[0].split(PermissionExpressionResolver.DEFAULT_EXPRESSION_SEPARATOR)[0];
    }

}
