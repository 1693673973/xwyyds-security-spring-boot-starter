package com.xwyyds.support;

import com.xwyyds.*;
import com.xwyyds.scope.Scope;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * 描述一个通用的权限
 */
public class GenericPermission implements DataPermission {

    private final PermissionResource resource;

    private final Actions actions;

    private @Nullable Scope scope;

    public GenericPermission(PermissionResource resource, Actions actions) {
        this(resource, actions, null);
    }

    public GenericPermission(PermissionResource resource, Actions actions, @Nullable Scope scope) {
        Assert.notNull(resource, "resource must not be null");
        Assert.notNull(actions, "actions must not be null");
        this.resource = resource;
        this.actions = actions;
        this.scope = scope;
    }

    @Override
    public PermissionResource getResource() {
        return this.resource;
    }

    @Override
    public Actions getActions() {
        return this.actions;
    }

    @Override
    public @Nullable Scope getScope() {
        return this.scope;
    }

    public void setScope(@Nullable Scope scope) {
        this.scope = scope;
    }
}
