package com.xwyyds.scope.ast;

import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * 描述一个条件连接符
 * <p>通常是{@code AndConnector}和{@code OrConnector}
 */
public abstract class ConditionConnector extends AbstractScopeNode {

    private final String name;


    public ConditionConnector(String name, AbstractScopeNode @Nullable ... operands) {
        super(operands);
        this.name = name;
    }

    public ConditionConnector(String name, String exprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super(exprStr, startPos, endPos, operands);
        this.name = name;
    }

    /**
     * 获取左条件节点
     *
     * @return 左条件节点
     */
    public AbstractScopeNode getLeftCondition() {
        return this.children[0];
    }

    /**
     * 获取右条件节点
     *
     * @return 右条件节点
     */
    public AbstractScopeNode getRightCondition() {
        return this.children[1];
    }

    /**
     * 获取条件连接名
     *
     * @return 条件连接名
     */
    public final String getConnectorName() {
        return this.name;
    }

    @Override
    protected boolean isCommutative() {
        return true;
    }
}
