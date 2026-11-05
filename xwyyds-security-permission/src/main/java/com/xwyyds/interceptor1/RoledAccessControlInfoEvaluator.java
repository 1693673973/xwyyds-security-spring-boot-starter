package com.xwyyds.interceptor1;

import com.xwyyds.AccessControlException;
import com.xwyyds.RoleRepository;
import com.xwyyds.annotation1.Logical;

import java.util.Set;

public class RoledAccessControlInfoEvaluator implements AccessControlInfoEvaluator {

    private final RoleRepository roleRepository;

    public RoledAccessControlInfoEvaluator(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public boolean evaluate(AccessControlInfo accessControlInfo) throws AccessControlException {
        if (accessControlInfo instanceof RoledAccessControlInfo roledAccessControlInfo) {
            long userId = 1L;
            String[] roleNames = roleRepository.getRoleNames(userId);
            Set<String> requiredRoleNames = roledAccessControlInfo.requiredRoleNames();
            Logical mode = roledAccessControlInfo.mode();
            return switch (mode) {
                case AND -> evaluateUsingAnd(Set.of(roleNames), requiredRoleNames);
                case OR -> evaluateUsingOr(Set.of(roleNames), requiredRoleNames);
            };
        }
        return false;
    }

    private boolean evaluateUsingAnd(Set<String> ownedRoleNames, Set<String> requiredRoleNames) throws AccessControlException {
        if (ownedRoleNames.containsAll(requiredRoleNames)) {
            return true;
//            throw new AccessControlException("您没有相关角色权限访问该资源！已拥有的角色：" + ownedRoleNames + " 需要的角色：" + requiredRoleNames);
        }
        return false;
    }

    private boolean evaluateUsingOr(Set<String> ownedRoleNames, Set<String> requiredRoleNames) throws AccessControlException {
        for (String requiredRoleName : requiredRoleNames) {
            if (ownedRoleNames.contains(requiredRoleName)) {
                return true;
            }
        }
        return false;
//        throw new AccessControlException("您没有相关角色权限访问该资源！已拥有的角色：" + ownedRoleNames + " 需要的角色：" + requiredRoleNames);
    }

    @Override
    public boolean support(AccessControlInfo accessControlInfo) {
        return accessControlInfo instanceof RoledAccessControlInfo;
    }

}
