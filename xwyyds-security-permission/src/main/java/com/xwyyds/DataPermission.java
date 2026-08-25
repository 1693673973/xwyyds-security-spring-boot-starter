package com.xwyyds;

import com.xwyyds.scope.Scope;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * 数据权限，暴露了权限作用域
 */
public interface DataPermission extends Permission {
    /**
     * 获取权限作用域
     *
     * @return 返回权限作用域，如果为{@code null}，则表示任意作用域
     */
    @Nullable Scope getScope();

    @Override
    default boolean includes(Permission required) {
        return required != null &&
                getResource().equals(required.getResource()) &&
                getActions().containsAll(required.getActions()) &&
                (required instanceof DataPermission that ? this.getScope().includes(that.getScope()) : this.getScope() == null);
    }

    default boolean permits(Object target){
        Assert.notNull(target, "target must not be null");
        return getScope().matches(target);
    }
}
