package com.xwyyds.interceptor;

public class AccessControlAttribute extends PermissionControlAttribute {

    public AccessControlAttribute(Builder builder) {
        super(builder);
    }

    public static class Builder extends PermissionControlAttribute.Builder {

        @Override
        public AccessControlAttribute build() {
            return new AccessControlAttribute(this);
        }
    }
}
