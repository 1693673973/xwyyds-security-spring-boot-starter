package com.xwyyds.scope.other;

import com.xwyyds.scope.evaluate.ScopeEvaluateContext;

public interface IndexAccessor {

    boolean canRead(ScopeEvaluateContext context, Object target, Object index);

    TypedValue read(ScopeEvaluateContext context, Object target, Object index);
}
