package com.xwyyds.scope.ast;

import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * 描述一个条件操作符
 * <p>常见的条件操作符有：
 * <ul>
 *     <li>{@code >, >=, <, <=, =, !=}  基础比较操作符
 *     <li>{@code LIKE}   模糊匹配操作符
 *     <li>{@code IN}   列表匹配操作符
 *     <li>{@code BETWEEN} 区间匹配操作符
 *     <li>{@code IS NULL, IS NOT NULL} 空值判断操作符
 * </ul>
 */
public abstract class ConditionOperator extends AbstractScopeNode {

    private final String name;

    protected ConditionOperator(String name, AbstractScopeNode @Nullable ... operands) {
        super(operands);
        this.name = name;
    }

    protected ConditionOperator(String name, String rootExprStr, int startPos, int endPos,
                                AbstractScopeNode @Nullable ... operands) {
        super(rootExprStr, startPos, endPos, operands);
        this.name = name;
    }

    /**
     * 将当前条件操作符取反
     * <p>默认情况下，将当前操作符的父节点指向一个{@code Not}节点
     * <p>子类可以重写该方法，重写后的方法不能替换或修改当前对象本身
     * @return 取反后的条件操作符
     */
    public ConditionOperator negate(){
        return Not.as(this);
    }

    /**
     * 判断是否为基础比较操作符{@code >, >=, <, <=, =, !=}
     */
    public boolean isBasicComparisonOperator(){
        return false;
    }



}
