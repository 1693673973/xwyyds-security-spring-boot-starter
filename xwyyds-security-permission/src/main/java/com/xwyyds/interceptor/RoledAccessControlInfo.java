package com.xwyyds.interceptor;

import com.xwyyds.annotation.RoledAccessControl;
import org.jspecify.annotations.Nullable;
import org.springframework.util.StringUtils;

import java.lang.annotation.Annotation;
import java.util.LinkedHashSet;
import java.util.Set;

public class RoledAccessControlInfo implements AccessControlInfo {

    private static final Set<String> NONE_ROLE_NAMES = Set.of();

    private Set<String> roleNames = NONE_ROLE_NAMES;

    @Override
    public Class<? extends Annotation> accessControlType() {
        return RoledAccessControl.class;
    }

    public Set<String> requiredRoleNames() {
        return this.roleNames;
    }

    public void addRoleNames(String... roleNames) {
        if (roleNames != null) {
            for (String roleName : roleNames) {
                addRoleName(roleName);
            }
        }
    }

    public void addRoleName(String roleName) {
        if (!StringUtils.hasText(roleName)) return;

        Set<String> roleNames = this.roleNames;
        if (roleNames == NONE_ROLE_NAMES) {
            Set<String> names = new LinkedHashSet<>(3);
            names.add(roleName);
            this.roleNames = names;
        }
        else {
            roleNames.add(roleName);
        }
    }

    @Override
    public String toString() {
        return roleNames.toString();
    }
}
