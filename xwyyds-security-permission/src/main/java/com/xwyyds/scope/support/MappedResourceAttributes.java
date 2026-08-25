package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.other.ResourceAttributes;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.Map;

/**
 * 描述某个权限资源拥有的属性
 * <p>允许快速判断是否包含某个属性名
 */
public class MappedResourceAttributes implements ResourceAttributes {

    /**
     * 资源属性映射，其中{@code key}为属性名,{@code value}为{@code ResourceAttribute}
     */
    private final Map<String, ResourceAttribute> attributeMapping;

    public MappedResourceAttributes(Map<String, ResourceAttribute> attributeMapping) {
        Assert.notNull(attributeMapping, "attributeMapping must not be null");
        this.attributeMapping = attributeMapping;
    }


    @Override
    public boolean contains(String attributeName) {
        return this.attributeMapping.containsKey(attributeName);
    }

    /**
     * 获取给定名称的属性
     *
     * @param name 属性名
     * @return 如果不存在，则返回{@code null}
     */
    @Override
    public @Nullable ResourceAttribute getAttribute(String name) {
        Assert.notNull(name, "name must not be null");
        return this.attributeMapping.get(name);
    }

    @Override
    public String toString() {
        return String.join(",", attributeMapping.keySet());
    }
}
