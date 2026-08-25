package com.xwyyds.scope.ast;

import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;

/**
 * {@code AndConnector}条件连接符
 */
public class AndConnector extends ConditionConnector {

    public AndConnector(AbstractScopeNode @Nullable ... operands) {
        super("and", operands);
    }

    public AndConnector(String exprStr, int startPos, int endPos,
                        AbstractScopeNode @Nullable ... operands) {
        super("and", exprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public boolean  matches(ResourceProperties properties) {
        return getLeftCondition().matches(properties) && getRightCondition().matches(properties);
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        return getLeftCondition().matches(properties, context) && getRightCondition().matches(properties, context);
    }
}
