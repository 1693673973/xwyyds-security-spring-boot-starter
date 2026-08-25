package com.xwyyds.scope.support;

import com.alibaba.fastjson2.JSON;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.utils.ScopeUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.Map;

public class MappedResourceProperties implements ResourceProperties {

    private final String resourceName;

    private final Map<String, Object> propertiesMapping;

    public MappedResourceProperties(String resourceName, Object source) {
        Assert.notNull(resourceName, "resourceName must not be null");
        Assert.notNull(source, "source must not be null");
        this.resourceName = resourceName;
        this.propertiesMapping = Collections.unmodifiableMap(JSON.parseObject(JSON.toJSONString(source)));
    }

    public MappedResourceProperties(String resourceName, Map<String, Object> propertiesMapping) {
        Assert.notNull(resourceName, "resourceName must not be null");
        Assert.notNull(propertiesMapping, "propertiesMapping must not be null");
        this.resourceName = resourceName;
        this.propertiesMapping = Collections.unmodifiableMap(propertiesMapping);
    }

    @Override
    public String getResourceName() {
        return this.resourceName;
    }

    @Override
    public @Nullable Object getPropertyValue(String propertyName) {
        return this.propertiesMapping.get(propertyName);
    }

    @Override
    public <T> T getPropertyValue(String propertyName, Class<T> expectedValueType) {
        return ScopeUtils.convert(this.propertiesMapping.get(propertyName), expectedValueType);
    }
}
