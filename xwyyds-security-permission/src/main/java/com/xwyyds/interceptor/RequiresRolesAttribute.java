package com.xwyyds.interceptor;

import org.springframework.util.Assert;

import java.util.Collections;
import java.util.Set;

public class RequiresRolesAttribute extends AccessControlAttribute {

    public RequiresRolesAttribute(Builder builder) {
        super(builder);
    }

    public enum Requires {
        ANY,
        ALL
    }

    public static class Builder extends AccessControlAttribute.Builder {

        private Set<String> requiresRoles = Collections.EMPTY_SET;

        private Requires mode;

        public void setMode(Requires mode) {
            Assert.notNull(mode, "requires mode must be not null!");
            this.mode = mode;
        }

        public void setRequiresRoles(Set<String> requiresRoles) {
            Assert.notNull(requiresRoles,"requiresRoles must be not null!");
            this.requiresRoles = requiresRoles;
        }

        public String getCondition(){

        }

        @Override
        public RequiresRolesAttribute build() {
            return new RequiresRolesAttribute(this);
        }
    }
}
