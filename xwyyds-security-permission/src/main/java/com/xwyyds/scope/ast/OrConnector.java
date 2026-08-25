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
 * {@code OR}条件连接符
 */
public class OrConnector extends ConditionConnector {

    public OrConnector(AbstractScopeNode @Nullable ... operands) {
        super("and", operands);
    }

    public OrConnector(String expr, int startPos, int endPos,
                       AbstractScopeNode @Nullable ... operands) {
        super("or", expr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }

    @Override
    public boolean matches(ResourceProperties properties) {
        if (getLeftCondition().matches(properties)) {
            return true;
        }
        return getRightCondition().matches(properties);
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        if (getLeftCondition().matches(properties, context)) {
            return true;
        }
        return getRightCondition().matches(properties, context);
    }
}
