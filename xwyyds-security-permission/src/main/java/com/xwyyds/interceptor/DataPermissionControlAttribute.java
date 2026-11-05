package com.xwyyds.interceptor;

import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Set;

public class DataPermissionControlAttribute extends PermissionControlAttribute {

    private final String resource;

    private final Set<String> actions;

    public DataPermissionControlAttribute(Builder builder) {
        super(builder);
        this.resource = builder.resource;
        this.actions = builder.actions;
    }

    public String getResource() {
        return this.resource;
    }

    public Set<String> getActions() {
        return this.actions;
    }

    public static class Builder extends PermissionControlAttribute.Builder {

        private String resource;

        private Set<String> actions = Collections.emptySet();

        public String getResource() {
            return this.resource;
        }

        public Set<String> getActions() {
            return this.actions;
        }

        public void setResource(String resource) {
            Assert.hasText(resource, "resource name must not be empty!");
            this.resource = resource;
        }

        public void setActions(String... actions) {
            this.actions = CollectionUtils.newLinkedHashSet(actions.length);
            for (String action : actions) {
                Assert.hasText(action, "action name must not be empty if specified!");
                this.actions.add(action);
            }
        }

        @Override
        public DataPermissionControlAttribute build() {
            return new DataPermissionControlAttribute(this);
        }
    }
}
