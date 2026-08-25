package com.xwyyds.scope.support;

import com.xwyyds.scope.other.*;
import com.xwyyds.scope.*;
import com.xwyyds.scope.ast.*;

import java.util.*;


/**
 * 作用域提取者
 * <p>从给定的抽象语法树中，提取作用域
 */
public class ScopeExtractor implements ScopeNodeProcessor<ScopeExtractorContext, Scope> {

    private static final int MAX_SCOPE_ITEM_COUNT = 20;

    private ScopeExtractorContext context;

    @Override
    public Scope doWithScopeNode(ScopeExtractorContext context, ScopeNode scopeNode) {
        this.context = context;
        return new Scope(process(scopeNode));
    }

    /**
     * 将给定的作用域节点视作根节点，处理该节点构成的树，提取出作用域
     *
     * @param scopeNode 给定一个作用域节点
     * @return 一组作用域项
     */
    private List<ScopeItem> process(ScopeNode scopeNode) {
        if (scopeNode instanceof AndConnector and) {
            return processAndNode(and.getLeftCondition(), and.getRightCondition());
        }
        else if (scopeNode instanceof OrConnector or) {
            return processOrNode(or.getLeftCondition(), or.getRightCondition());
        }
        else if (scopeNode instanceof ConditionOperator conditionOperator) {
            return processConditionOperatorNode(conditionOperator);
        }
        throw new IllegalArgumentException(String.format("不支持处理该类型的作用域节点，该节点类型为：%s 。", scopeNode.getClass().getSimpleName()));
    }

    /**
     * 处理{@code or}类型的作用域节点
     *
     * @param left  {@code or}的左子节点
     * @param right {@code or节点}的右子节点
     * @return 处理后的作用域项
     */
    private List<ScopeItem> processOrNode(ScopeNode left, ScopeNode right) {
        List<ScopeItem> leftResult = process(left);
        List<ScopeItem> rightResult = process(right);
        int count = leftResult.size() + rightResult.size();
        checkScopeItemCount(count);

        List<ScopeItem> result = new ArrayList<>(count);
        result.addAll(leftResult);
        result.addAll(rightResult);
        return result;
    }


    /**
     * 处理{@code and}类型的作用域节点
     *
     * @param left  {@code and节点}的左子节点
     * @param right {@code and节点}的右子节点
     * @return 处理后的作用域项
     */
    private List<ScopeItem> processAndNode(ScopeNode left, ScopeNode right) {
        List<ScopeItem> leftResult = process(left);
        List<ScopeItem> rightResult = process(right);
        // A and B

        // (A and B) and (C and D)              (A or B) and (C or D)
        // (A and B) and (C or D)               (A or B) and (C and D)

        // not(A and B) and not(C and D)        not(A or B) and not(C or D)
        // not(A and B) and not(C or D)         not(A or B) and not(C and D)
        int count = leftResult.size() * rightResult.size();
        checkScopeItemCount(count);

        List<ScopeItem> result = new ArrayList<>(count);
        for (ScopeItem lsi : leftResult) {
            for (ScopeItem rsi : rightResult) {
                result.add(ScopeItem.and(lsi, rsi));
            }
        }
        return result;
    }

    /**
     * 检查作用域项的最大数量
     *
     * @param count 当前数量
     */
    private void checkScopeItemCount(int count) {
        if (count > MAX_SCOPE_ITEM_COUNT) {
            throw new IllegalArgumentException(String.format("作用域表达式展开后的作用域项超过最多数量限制,最多数量为:%s ,当前数量为：%s 。", MAX_SCOPE_ITEM_COUNT, count));
        }
    }

    /**
     * 处理条件操作符节点
     *
     * @param conditionOperator 条件操作符
     * @return 返回一组作用域项
     */
    private List<ScopeItem> processConditionOperatorNode(ScopeNode conditionOperator) {
        if (conditionOperator instanceof Not notOperator) {
            return processNotOperand(notOperator.getOperand());
        }
        return List.of(getScopeItem(conditionOperator));
    }

    /**
     * 获取一个作用域项
     *
     * @param conditionOperator 给定一个条件操作符
     * @return 一个作用域项
     */
    private ScopeItem getScopeItem(ScopeNode conditionOperator) {
        Constraint<?> constraint = getConstraint(conditionOperator);
        return new ScopeItem(Map.of(constraint.getConstraintName(), constraint));
    }

    /**
     * 获取属性约束
     *
     * @param conditionOperator 给定一个条件操作符
     * @return 属性约束
     */
    private <T extends Comparable<T>> Constraint<T> getConstraint(ScopeNode conditionOperator) {
        ScopeNode node;
        if (conditionOperator instanceof Not notOperator) {
            node = notOperator.getOperand().getChild(0);
        }
        else {
            node = conditionOperator.getChild(0);
        }

        String constraintName;
        Class<?> valueType;
        if (node instanceof PropertyReference propertyReference) {
            constraintName = propertyReference.getName();
            valueType = propertyReference.getValueType();
        }
        else if (node instanceof CompoundExpression compoundExpression) {
            constraintName = compoundExpression.getName();
            valueType = compoundExpression.getValueType();
        }
        else {
            throw new IllegalStateException();
        }

        return new SimpleConstraint<>(constraintName,valueType, conditionOperator);
    }

    /**
     * 处理{@code not}节点
     *
     * @param operand {@code not}节点的操作数节点
     * @return 一组作用域项
     */
    private List<ScopeItem> processNotOperand(ScopeNode operand) {

        if (operand instanceof AndConnector node) {//not(A and B)  等价于 not A or not B
            return processOrNode(Not.as(node.getLeftCondition()), Not.as(node.getRightCondition()));
        }
        else if (operand instanceof OrConnector node) {//not(A or B)  等价于 not A and not B
            return processAndNode(Not.as(node.getLeftCondition()), Not.as(node.getRightCondition()));
        }
        else if (operand instanceof Not node) {//not(not( ... ))
            return process(node.getOperand());
        }
        else if (operand instanceof ConditionOperator node) {
            if (node.isBasicComparisonOperator() || node instanceof Is) {//not(id > 1),not(id >= 1),not(id <= 1),not(id < 1),not(id = 1),not(id != 1)
                return processConditionOperatorNode(node.negate());
            }
            return List.of(getScopeItem(Not.as(node)));//not in, not like, not between
        }
        else {
            throw new IllegalArgumentException("not节点的子节点的类型错误！");
        }
    }

    public ScopeExtractorContext getContext() {
        return this.context;
    }

}
