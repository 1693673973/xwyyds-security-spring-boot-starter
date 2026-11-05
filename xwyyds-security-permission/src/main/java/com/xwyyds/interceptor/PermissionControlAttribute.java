package com.xwyyds.interceptor;

import org.springframework.util.Assert;

import java.util.function.Supplier;

public abstract class PermissionControlAttribute {

    private final String name;

    private final String condition;

    protected PermissionControlAttribute(Builder builder) {
        this.name = builder.name;
        this.condition = builder.condition;
    }

    public String getName() {
        return this.name;
    }

    public String getCondition() {
        return this.condition;
    }

    public abstract static class Builder {

        private String name;

        private String condition;

        public String getCondition() {
            return this.condition;
        }

        public void setCondition(String condition) {
            Assert.notNull(condition, "condition must not be null!");
            this.condition = condition;
        }

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            Assert.hasText(name, "Name must not be empty!");
            this.name = name;
        }

        protected abstract PermissionControlAttribute build();

    }
}
