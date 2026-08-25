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

import java.util.Set;

public class In extends ConditionOperator {

    public In(String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super("in", rootExprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        AbstractScopeNode attribute = ScopeUtils.getAttribute(this);
        String attributeName = attribute.getRootExprStr().substring(attribute.getStartPos(), attribute.getEndPos());
        Class<?> valueType = properties.getPropertyValue(attributeName).getClass();

        Set<?> currentValues = ScopeUtils.getValuesFromInlineSet(getChild(1, InlineSet.class), valueType);
        Object targetValue = properties.getPropertyValue(attributeName);
        return currentValues.contains(targetValue);
    }
}
