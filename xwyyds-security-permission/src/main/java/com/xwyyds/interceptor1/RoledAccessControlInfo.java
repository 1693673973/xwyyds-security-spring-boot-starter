package com.xwyyds.interceptor1;

import com.xwyyds.annotation1.Logical;
import com.xwyyds.annotation1.RoledAccessControl;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.Set;

public record RoledAccessControlInfo(Set<String> requiredRoleNames, Logical mode) implements AccessControlInfo {

    public RoledAccessControlInfo(Set<String> requiredRoleNames, Logical mode) {
        this.requiredRoleNames = requiredRoleNames == null ? Collections.EMPTY_SET :
                Collections.unmodifiableSet(requiredRoleNames);
        this.mode = mode;
    }

    @Override
    public Class<? extends Annotation> accessControlType() {
        return RoledAccessControl.class;
    }

}
