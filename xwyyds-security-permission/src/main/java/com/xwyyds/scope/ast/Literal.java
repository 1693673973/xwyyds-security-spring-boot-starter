package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;


/**
 * 表示一个字面量（布尔、字符串、数字的通用父类）
 */
public abstract class Literal extends AbstractScopeNode {

    protected final String originalValue;

    protected @Nullable TypedValue typedValue;

    public Literal() {
        this.originalValue = null;
    }

    public Literal(String originalValue, String exprStr, int startPos, int endPos) {
        super(exprStr, startPos, endPos);
        this.originalValue = originalValue;
    }

    /**
     * Determine if this literal represents a number.
     *
     * <p>确定此字面量是否表示一个数字。
     *
     * @return {@code true} if this literal represents a number
     *
     * <p>如果此字面量表示一个数字，则返回 {@code true}</p>
     * @since 6.1
     */
    public boolean isNumberLiteral() {
        return (this instanceof IntLiteral || this instanceof LongLiteral || this instanceof FloatLiteral || this instanceof RealLiteral);
    }

    public String getOriginalValue() {
        return originalValue;
    }

    public @Nullable Object getValue() {
        TypedValue typedValue = this.typedValue;
        return typedValue != null ? typedValue.getValue() : null;
    }

    public void setTypedValue(@Nullable TypedValue value) {
        this.typedValue = value;
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return this.typedValue;
    }

    public abstract Class<?> getValueType();
}
