package com.xwyyds.interceptor;

public class RequiresReadAttribute extends RequiresPermissionsAttribute {

    public RequiresReadAttribute(Builder builder) {
        super(builder);
    }

    public static class Builder extends RequiresPermissionsAttribute.Builder {


        @Override
        public RequiresReadAttribute build() {
            return new RequiresReadAttribute(this);
        }
    }
}
