package com.xwyyds.interceptor;

import org.springframework.util.Assert;

import java.util.Collections;
import java.util.Set;

public class RequiresRolesAttribute extends AccessControlAttribute {

    public RequiresRolesAttribute(Builder builder) {
        super(builder);
    }

    public static class Builder extends AccessControlAttribute.Builder {
        @Override
        public RequiresRolesAttribute build() {
            return new RequiresRolesAttribute(this);
        }
    }
}
