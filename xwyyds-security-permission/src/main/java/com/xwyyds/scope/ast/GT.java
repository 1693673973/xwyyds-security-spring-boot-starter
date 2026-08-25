package com.xwyyds.scope.ast;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.scope.support.MappedResourceProperties;
import com.xwyyds.utils.ScopeUtils;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.Map;

public class GT extends ConditionOperator {

    public GT(AbstractScopeNode @Nullable ... operands) {
        super(">", operands);
    }

    public GT(String rootExprStr, int startPos, int endPos,
              AbstractScopeNode @Nullable ... operands) {
        super(">", rootExprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public ConditionOperator negate() {
        return new LE(this.getChild(0, AbstractScopeNode.class), this.getChild(1, Literal.class));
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
        Object currentValue = ScopeUtils.getLiteralValue(this, valueType);
        Object targetValue = properties.getPropertyValue(attributeName);
        return targetValue != null && ScopeUtils.compare(currentValue, targetValue) < 0;
    }


}
