package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;

public class CompoundExpression extends AbstractScopeNode {

    private String name;

    private Class<?> valueType;

    public CompoundExpression(Class<?> valueType,String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super(rootExprStr, startPos, endPos, operands);
        this.name = rootExprStr.substring(startPos, endPos);
        this.valueType = valueType;
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        int count = getChildCount();
        TypedValue result = getChild(0).getTypedValue(state);
        for (int i = 1; i < count; i++) {
            try {
                state.pushContextObject(result);
                result = getChild(i).getTypedValue(state);
            } finally {
                state.popContextObject();
            }
        }
        return result;
    }

    public String getName() {
        return name;
    }

    public Class<?> getValueType() {
        return valueType;
    }
}
