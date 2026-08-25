package com.xwyyds.scope.other;


import org.springframework.util.Assert;

/**
 * 描述一个权限资源的属性
 */
public record ResourceAttribute(String attributeName, Class<?> valueType) {

    public ResourceAttribute {
        Assert.notNull(attributeName, "attribute name must not be null");
        Assert.notNull(valueType, "attribute value type must not be null");
    }
}
