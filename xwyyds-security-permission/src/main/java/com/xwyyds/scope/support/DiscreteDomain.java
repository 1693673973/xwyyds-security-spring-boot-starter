package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ValueDomain;

import java.util.Set;

/**
 * 离散域
 */
public record DiscreteDomain<T>(Set<T> values, boolean negated) implements ValueDomain<T> {

    @Override
    public boolean isIncluded(ValueDomain<T> target) {
        if (target instanceof DiscreteDomain<T>(Set<T> targetValues, boolean targetNegated)) {
            Set<T> current = this.values;
            if (current.size() < targetValues.size()) {
                return false;
            }
            if (current.containsAll(targetValues)) {
                return this.negated == targetNegated;
            }
            return false;
        }
        return false;
    }

    @Override
    public ValueDomain<T> and(ValueDomain<T> target) {
        return null;
    }

}
