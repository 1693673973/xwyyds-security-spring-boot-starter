package com.xwyyds.interceptor;

public class RequiresWriteAttribute extends RequiresPermissionsAttribute{

    public RequiresWriteAttribute(Builder builder) {
        super(builder);
    }

    public static class Builder extends RequiresPermissionsAttribute.Builder{
        @Override
        public RequiresWriteAttribute build() {
            return new RequiresWriteAttribute(this);
        }
    }
}
