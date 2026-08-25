package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

public interface TypeComparator {

    boolean canCompare(@Nullable Object current, @Nullable Object target);

    int compare(@Nullable Object current, @Nullable Object target);
}
