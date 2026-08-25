package com.xwyyds.scope.ast;

import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.*;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.utils.ScopeUtils;
import org.jspecify.annotations.Nullable;

public class Is extends ConditionOperator {

    public Is(AbstractScopeNode attribute, AbstractScopeNode value) {
        super("is", attribute, value);
    }

    public Is(String rootExprStr, int startPos, int endPos,
              AbstractScopeNode @Nullable ... operands) {
        super("is", rootExprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public ConditionOperator negate() {// is ture/false/null/not null
        AbstractScopeNode attribute = getChild(0, AbstractScopeNode.class);
        AbstractScopeNode value = getChild(1, AbstractScopeNode.class);
        if (value instanceof BooleanLiteral booleanValue) {
            value = booleanValue.negate();
        }
        else if (value instanceof Not notOperator) {
            value = notOperator.getOperand();
        }
        else {
            value = Not.as(value);
        }
        return new Is(attribute, value);
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        AbstractScopeNode attribute = ScopeUtils.getAttribute(this);
        String attributeName = attribute.getRootExprStr().substring(attribute.getStartPos(), attribute.getEndPos());

        Object attributeValue = properties.getPropertyValue(attributeName);
        ScopeNode node = getChild(0);
        Class<?> valueType = properties.getPropertyValue(attributeName).getClass();
        if (node instanceof Not notOperator && notOperator.getOperand() instanceof NullLiteral) {
            return attributeValue != null;
        }
        else if (node instanceof NullLiteral) {
            return attributeValue == null;
        }
        else if (node instanceof BooleanLiteral booleanLiteral) {
            return ScopeUtils.compare(ScopeUtils.getValueFromLiteral(booleanLiteral,valueType), attributeValue) == 0;
        }
        return false;
    }
}
