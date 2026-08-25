package com.xwyyds.scope.other;

/**
 * 表示一个值域
 */
public interface ValueDomain<T>{

    /**
     * 当前值域是否包含目标值域
     * @param target 目标值域
     * @return 如果包含目标值域，则返回{@code true}
     */
    boolean isIncluded(ValueDomain<T> target);

    ValueDomain<T> and(ValueDomain<T> target);
}
