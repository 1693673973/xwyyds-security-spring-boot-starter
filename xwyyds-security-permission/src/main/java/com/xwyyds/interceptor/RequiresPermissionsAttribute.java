package com.xwyyds.interceptor;

public class RequiresPermissionsAttribute extends AccessControlAttribute {

    public RequiresPermissionsAttribute(Builder builder) {
        super(builder);
    }

    public static class Builder extends AccessControlAttribute.Builder {
        @Override
        public RequiresPermissionsAttribute build() {
            return new RequiresPermissionsAttribute(this);
        }
    }
}
