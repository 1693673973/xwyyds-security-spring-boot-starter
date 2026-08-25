package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ValueDomain;

/**
 * 描述一个单值域
 */
public record SingleDomain<T extends Comparable<T>>(T value, boolean negated) implements ValueDomain<T> {

    @Override
    public boolean isIncluded(ValueDomain<T> target) {
        if (target instanceof SingleDomain<T>(T targetValue, boolean targetNegated)) {
            int t = this.value.compareTo(targetValue);
            if (t != 0) {
                return false;
            }
            return this.negated == targetNegated;
        }
        return false;
    }

    @Override
    public ValueDomain<T> and(ValueDomain<T> target) {
        return null;
    }

}
