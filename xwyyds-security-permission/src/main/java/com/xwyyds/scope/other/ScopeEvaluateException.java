package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

public class ScopeEvaluateException extends ScopeExpressionException {


    public ScopeEvaluateException(String message) {
        super(message);
    }

    public ScopeEvaluateException(String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    public ScopeEvaluateException(@Nullable String expressionString, String message) {
        super(expressionString, message);
    }

    public ScopeEvaluateException(@Nullable String expressionString, String message, Throwable cause) {
        super(expressionString, message, cause);
    }

    public ScopeEvaluateException(@Nullable String expressionString, int position, String message) {
        super(expressionString, position, message);
    }

    public ScopeEvaluateException(@Nullable String expressionString, int position, String message, Throwable cause) {
        super(expressionString, position, message, cause);
    }
}
