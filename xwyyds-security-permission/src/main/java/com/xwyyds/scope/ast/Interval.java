package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;

/**
 * 描述一个闭区间
 */
public class Interval extends AbstractScopeNode {

    private final Literal lower;

    private final Literal upper;

    public Interval(String exprStr, int startPos, int endPos, Literal lower, Literal upper) {
        super(exprStr, startPos, endPos);
        this.lower = lower;
        this.upper = upper;
    }

    public Literal getUpper() {
        return this.upper;
    }

    public Literal getLower() {
        return this.lower;
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }
}
