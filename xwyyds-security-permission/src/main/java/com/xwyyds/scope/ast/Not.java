package com.xwyyds.scope.ast;

import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.*;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;

public class Not extends ConditionOperator {


    public Not(AbstractScopeNode operand) {
        super("not", operand);
    }
    public Not(String rootExprStr, int startPos, int endPos, AbstractScopeNode operand) {
        super("not", rootExprStr, startPos, endPos, operand);
    }

    public AbstractScopeNode getOperand() {
        return super.children[0];
    }

    public boolean hasInLikeBetweenOperand() {
        ScopeNode operand = getOperand();
        return  operand instanceof In || operand instanceof Between || operand instanceof Like;
    }

    public static Not as(AbstractScopeNode operand) {
        return new Not(operand);
    }

    public ConditionOperator negate(){
        AbstractScopeNode operand = this.getOperand();
        if (operand instanceof ConditionOperator conditionOperator) {
            return conditionOperator;
        }
        throw new UnsupportedOperationException("当前子节点的类型不支持取反，仅支持条件操作符进行取反！");
    }

    @Override
    public boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        return !getOperand().matches(properties, context);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return null;
    }
}
