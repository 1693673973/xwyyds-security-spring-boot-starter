package com.xwyyds.scope.ast;


import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.scope.support.PatternDomain;
import com.xwyyds.utils.ScopeUtils;
import org.jspecify.annotations.Nullable;

public class Like extends ConditionOperator {

    public Like(String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super("like", rootExprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        AbstractScopeNode attribute = ScopeUtils.getAttribute(this);
        String attributeName = attribute.getRootExprStr().substring(attribute.getStartPos(), attribute.getEndPos());

        Object attributeValue = properties.getPropertyValue(attributeName);
        if (attributeValue instanceof String value) {
            String originalValue = this.getChild(1, Literal.class).getOriginalValue();
            return PatternDomain.LikePatternMatcher.INSTANCE.isMatch(originalValue, value);
        }
        return false;
    }
}
