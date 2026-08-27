package com.xwyyds;

import com.xwyyds.support.PermissionResources;

final class PermitAllPermission implements Permission {

    static final Permission INSTANCE = new PermitAllPermission();

    @Override
    public PermissionResource getResource() {
        return PermissionResources.ANY;
    }

    @Override
    public Actions getActions() {
        return Actions.ALL;
    }

    @Override
    public boolean includes(Permission required) {
        return true;
    }

    @Override
    public String toString() {
        return "Permission.PERMIT_ALL";
    }
}
