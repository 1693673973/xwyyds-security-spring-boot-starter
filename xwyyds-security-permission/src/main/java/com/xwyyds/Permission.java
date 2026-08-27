package com.xwyyds;

/**
 * 描述对某个资源具有哪些操作
 */
public interface Permission {

    Permission PERMIT_ALL = PermitAllPermission.INSTANCE;

    /**
     * 该权限是针对哪个资源？
     */
    PermissionResource getResource();

    /**
     * 该权限具备哪些操作？
     */
    Actions getActions();

    /**
     * 当前权限是否包含目标权限
     */
    default boolean includes(Permission required) {
        return required != null &&
                getResource().equals(required.getResource()) &&
                getActions().containsAll(required.getActions());
    }


}
