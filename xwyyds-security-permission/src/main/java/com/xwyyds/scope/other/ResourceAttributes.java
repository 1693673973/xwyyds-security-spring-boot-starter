package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

/**
 * 描述一个资源的所有属性
 */
public interface ResourceAttributes {

    boolean contains(String attributeName);

    @Nullable ResourceAttribute getAttribute(String attributeName);

}
