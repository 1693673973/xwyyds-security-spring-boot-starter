package com.xwyyds.interceptor;

public interface RequiresRolesOperations {

    boolean hasRole(String role);

    boolean hasAnyRoles(String... roles);

    boolean hasAllRoles(String... roles);
}
