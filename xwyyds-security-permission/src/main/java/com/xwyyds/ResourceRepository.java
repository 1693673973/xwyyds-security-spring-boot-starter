package com.xwyyds;


import org.jspecify.annotations.Nullable;

/**
 * 权限资源仓储
 */
public interface ResourceRepository {

    @Nullable PermissionResource get(String resourceName);

}
