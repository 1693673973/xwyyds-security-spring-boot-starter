package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

/**
 * 描述需要进行数据权限处理的资源属性信息，包含属性值
 */
public interface ResourceProperties {

    String getResourceName();

    @Nullable Object getPropertyValue(String propertyName);

    <T> T getPropertyValue(String propertyName, Class<T> expectedValueType);
}
