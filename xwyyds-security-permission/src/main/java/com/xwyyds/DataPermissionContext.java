package com.xwyyds;

public interface DataPermissionContext {

    String getResourceName();

    PermissionResource getResource();

    Action getAction();
}
