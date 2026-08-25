package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;

import java.util.Set;

/**
 * 表示表达式中的一个Set集合
 */
public class InlineSet extends AbstractScopeNode {

    private final Set<Literal> values;

    public InlineSet(String rootExprStr, int startPos, int endPos, Set<Literal> values) {
        super(rootExprStr, startPos, endPos);
        this.values = values;
    }

    public void add(Literal literal) {
        values.add(literal);
    }

    public Set<Literal> getValues() {
        return this.values;
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }
}
