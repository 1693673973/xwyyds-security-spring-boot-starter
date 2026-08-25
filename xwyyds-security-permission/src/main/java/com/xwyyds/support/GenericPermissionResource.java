package com.xwyyds.support;

import com.xwyyds.PermissionResource;
import com.xwyyds.ResourceType;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.Objects;

/**
 * 一个通用的权限资源
 */
public class GenericPermissionResource implements PermissionResource {

    private final String resourceName;

    private final ResourceType resourceType;

    private final String resourceSource;

    public GenericPermissionResource(String resourceName, ResourceType resourceType, String resourceSource) {
        Assert.hasText(resourceName, "resourceName must not be empty");
        Assert.notNull(resourceType, "resourceType must not be empty");
        Assert.hasText(resourceSource, "resourceSource must not be empty");
        this.resourceName = resourceName;
        this.resourceType = resourceType;
        this.resourceSource = resourceSource;
    }

    @Override
    public String getName() {
        return this.resourceName;
    }

    @Override
    public ResourceType getType() {
        return this.resourceType;
    }

    @Override
    public String getSource() {
        return this.resourceSource;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof GenericPermissionResource that &&
                this.resourceName.equals(that.getName()) &&
                this.resourceType.equals(that.getType()) &&
                this.resourceSource.equals(that.getSource()));

    }

    @Override
    public int hashCode() {
        return Objects.hash(resourceName, resourceType, resourceSource);
    }

    @Override
    public String toString() {
        return "GenericPermissionResource{" +
                "resourceName='" + resourceName + '\'' +
                ", resourceType='" + resourceType + '\'' +
                ", resourceSource='" + resourceSource + '\'' +
                '}';
    }
}
