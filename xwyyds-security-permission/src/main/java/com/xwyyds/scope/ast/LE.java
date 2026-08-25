package com.xwyyds.scope.ast;


import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.utils.ScopeUtils;
import org.jspecify.annotations.Nullable;

public class LE extends ConditionOperator {

    public LE(AbstractScopeNode @Nullable ... operands) {
        super("<=", operands);
    }

    public LE(String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super("<=", rootExprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public ConditionOperator negate() {
        return new GT(this.getChild(0, AbstractScopeNode.class), this.getChild(1, Literal.class));
    }

    @Override
    public boolean isBasicComparisonOperator() {
        return true;
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        AbstractScopeNode attribute = ScopeUtils.getAttribute(this);
        String attributeName = attribute.getRootExprStr().substring(attribute.getStartPos(), attribute.getEndPos());
        Class<?> valueType = properties.getPropertyValue(attributeName).getClass();

        Object currentValue = ScopeUtils.getLiteralValue(this,valueType);
        Object targetValue = properties.getPropertyValue(attributeName);
        return targetValue != null && ScopeUtils.compare(currentValue, targetValue) >= 0;
    }
}
