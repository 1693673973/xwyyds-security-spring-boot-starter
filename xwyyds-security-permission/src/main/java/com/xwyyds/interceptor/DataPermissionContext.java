package com.xwyyds.interceptor;

import com.xwyyds.DataPermission;

import java.util.Collection;

public class DataPermissionContext {

    private final Collection<DataPermission> dataPermissions;

    public DataPermissionContext(Collection<DataPermission> dataPermissions) {
        this.dataPermissions = dataPermissions;
    }

    public Collection<DataPermission> getDataPermissions() {
        return dataPermissions;
    }
}
