package com.xwyyds;

import java.util.Collection;

public interface PermissionRepository {

    Collection<Permission> getPermissions(long userId);

    Collection<Permission> getPermissions(long userId, String resourceName);
}
