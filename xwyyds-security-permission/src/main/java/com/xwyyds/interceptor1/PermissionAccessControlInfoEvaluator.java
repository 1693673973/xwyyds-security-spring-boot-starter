package com.xwyyds.interceptor1;

import com.xwyyds.AccessControlException;
import com.xwyyds.Permission;
import com.xwyyds.PermissionExpressionResolver;
import com.xwyyds.PermissionRepository;
import com.xwyyds.annotation1.Logical;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PermissionAccessControlInfoEvaluator implements AccessControlInfoEvaluator {

    private final PermissionRepository permissionRepository;

    private final PermissionExpressionResolver permissionExpressionResolver;

    public PermissionAccessControlInfoEvaluator(PermissionRepository permissionRepository, PermissionExpressionResolver permissionExpressionResolver) {
        this.permissionRepository = permissionRepository;
        this.permissionExpressionResolver = permissionExpressionResolver;
    }

    @Override
    public boolean evaluate(AccessControlInfo accessControlInfo) throws AccessControlException {
        if (accessControlInfo instanceof PermissionAccessControlInfo permissionAccessControlInfo) {
            long userId = 1L;
            //1.获取已拥有的权限
            String resourceName = permissionAccessControlInfo.getResourceName();
            Collection<Permission> permissions = this.permissionRepository.getPermissions(userId, resourceName);

            //2.获取需要的权限
            Set<String> permissionExpressions = permissionAccessControlInfo.requiredPermissions();
            List<Permission> requiredPermissions = permissionExpressions.stream()
                    .map(this.permissionExpressionResolver::resolve)
                    .collect(Collectors.toUnmodifiableList());
            //3.评估权限
            return evaluate(permissions, requiredPermissions, permissionAccessControlInfo.mode());
        }
        return false;
    }

    private boolean evaluate(Collection<Permission> ownedPermissions, Collection<Permission> requiredPermissions, Logical mode) {
        return switch (mode) {
            case AND -> evaluateUsingAndMode(ownedPermissions, requiredPermissions);
            case OR -> evaluateUsingOrMode(ownedPermissions, requiredPermissions);
        };
    }

    private boolean evaluateUsingAndMode(Collection<Permission> ownedPermissions, Collection<Permission> requiredPermissions) {
        for (Permission requiredPermission : requiredPermissions) {//通常情况下，requiredPermissions只有一个，不会存在性能问题
            if (!includes(ownedPermissions, requiredPermission)) {
                return false;
            }
        }
        return true;
    }

    private boolean evaluateUsingOrMode(Collection<Permission> ownedPermissions, Collection<Permission> requiredPermissions) {
        for (Permission requiredPermission : requiredPermissions) {
            if (includes(ownedPermissions, requiredPermission)) {
                return true;
            }
        }
        return false;
    }

    private boolean includes(Collection<Permission> ownedPermissions, Permission requiredPermission) {
        for (Permission ownedPermission : ownedPermissions) {
            if (ownedPermission.includes(requiredPermission)) {
                return true;
            }
        }
        return false;
    }


    @Override
    public boolean support(AccessControlInfo accessControlInfo) {
        return accessControlInfo instanceof PermissionAccessControlInfo;
    }

}
