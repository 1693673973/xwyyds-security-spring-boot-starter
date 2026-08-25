package com.xwyyds.scope;

import com.xwyyds.scope.other.ValueDomain;

public interface Constraint<T extends Comparable<T>> {

    boolean includes(Constraint<?> target);

    String getConstraintName();

    ValueDomain<T> getValueDomain();
}
