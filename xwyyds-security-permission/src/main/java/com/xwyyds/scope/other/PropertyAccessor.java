package com.xwyyds.scope.other;

import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import org.jspecify.annotations.Nullable;

public interface PropertyAccessor extends TargetedAccessor {

    boolean canRead(ScopeEvaluateContext context, @Nullable Object target, String propertyName);

    TypedValue read(ScopeEvaluateContext context, @Nullable Object target, String propertyName);
}
