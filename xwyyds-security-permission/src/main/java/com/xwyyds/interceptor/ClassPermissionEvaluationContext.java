package com.xwyyds.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.expression.spel.support.StandardEvaluationContext;

public class ClassPermissionEvaluationContext extends StandardEvaluationContext {

    public ClassPermissionEvaluationContext(@Nullable Object rootObject) {
        super(rootObject);
    }
}
