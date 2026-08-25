package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.ScopeNode;
import com.xwyyds.scope.other.TypedValue;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;

public abstract class AbstractScopeNode implements ScopeNode {

    private static final AbstractScopeNode[] NO_CHILDREN = new AbstractScopeNode[0];

    private final String rootExprStr;

    private final int startPos;

    private final int endPos;

    protected AbstractScopeNode[] children = NO_CHILDREN;

    private @Nullable AbstractScopeNode parent;

    private int hashcode = -1;

    protected AbstractScopeNode(AbstractScopeNode @Nullable ... operands) {
        this.rootExprStr = "";
        this.startPos = -1;
        this.endPos = -1;
        if (!ObjectUtils.isEmpty(operands)) {
            this.children = operands;
            for (AbstractScopeNode operand : operands) {
                Assert.notNull(operand, "operand must not be null");
                operand.parent = this;
            }
        }
    }

    protected AbstractScopeNode(String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        this.rootExprStr = rootExprStr;
        this.startPos = startPos;
        this.endPos = endPos;
        if (!ObjectUtils.isEmpty(operands)) {
            this.children = operands;
            for (AbstractScopeNode operand : operands) {
                Assert.notNull(operand, "operand must not be null");
                operand.parent = this;
            }
        }
    }

    @Override
    public ScopeNode getChild(int index) {
        return this.children[index];
    }

    @Override
    public <T extends ScopeNode> T getChild(int index, Class<T> expectedType) {
        ScopeNode child = this.children[index];
        if (expectedType.isInstance(child)) {
            return expectedType.cast(child);
        }
        throw new IllegalArgumentException(String.format("期待的类型与实际的类型不符合，期待的类型为：%s , 实际类型为: %s ", expectedType.getSimpleName(), child.getClass().getSimpleName()));
    }

    @Override
    public int getChildCount() {
        return this.children.length;
    }

    @Override
    public @Nullable Object getValue(ExpressionState state) throws ScopeEvaluateException {
        return getValueInternal(state).getValue();
    }

    @Override
    public TypedValue getTypedValue(ExpressionState state) throws ScopeEvaluateException {
        return getValueInternal(state);
    }

    public abstract TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException;

    public int getStartPos() {
        return this.startPos;
    }

    public int getEndPos() {
        return this.endPos;
    }

    public String getRootExprStr() {
        return this.rootExprStr;
    }

    public ScopeNode[] getChildren() {
        return this.children;
    }

    public AbstractScopeNode getParent() {
        return this.parent;
    }
    /**
     * 当前节点是否满足交换律
     * <p>默认为{@code fale}，{@code AndConnector}和{@code OrConnector}需重写该方法
     */
    protected boolean isCommutative() {
        return false;
    }

    /**
     * 获取该节点字面量本身的hashcode值，不包括子节点
     *
     * @return 该节点字面量本身的hashcode值
     */
    private int currentHashcode() {
        return rootExprStr.substring(startPos, endPos).hashCode();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (other instanceof AbstractScopeNode that) {
            String thisSubExprStr = this.rootExprStr.substring(this.startPos, this.endPos);
            String thatSubExprStr = that.rootExprStr.substring(that.startPos, that.endPos);
            if (thisSubExprStr.equals(thatSubExprStr)) {
                if (isCommutative()) {
                    return commutativeEquals(this.children, that.children);
                }
                else {
                    return Arrays.equals(children, that.children);
                }
            }
        }
        return false;
    }

    private boolean commutativeEquals(AbstractScopeNode[] c1, AbstractScopeNode[] c2) {
        if (c1 == c2) {
            return true;
        }
        int length = c1.length;
        if (length == c2.length && length == 2) {
            AbstractScopeNode leftC1 = c1[0];
            AbstractScopeNode rightC1 = c1[1];
            AbstractScopeNode leftC2 = c2[0];
            AbstractScopeNode rightC2 = c2[1];

            if (leftC1.equals(leftC2) && rightC1.equals(rightC2)) {
                return true;
            }
            return leftC1.equals(rightC2) && leftC2.equals(rightC1);
        }
        return false;
    }

    @Override
    public int hashCode() {
        int hash = this.hashcode;
        if (hash != -1) {
            return hash;
        }
        if (isCommutative()) {
            hash = commutativeHash();
        }
        else {
            hash = this.children.length > 0 ? 31 * Arrays.hashCode(children) + currentHashcode() : currentHashcode();
        }
        this.hashcode = hash;
        return hash;
    }

    private int commutativeHash() {
        int childHash = this.children[0].hashCode() + this.children[1].hashCode();
        return 31 * childHash + currentHashcode();
    }
}
