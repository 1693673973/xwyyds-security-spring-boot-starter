package com.xwyyds.scope.other;

import com.xwyyds.SecurityException;
import org.jspecify.annotations.Nullable;

/**
 * 处理权限作用域表达式时可能发生的异常的超类
 */
public class ScopeExpressionException extends SecurityException {

    private final @Nullable String expressionString;

    private final int position;// -1 表示未知；在所有合理情况下都应该已知。

    /**
     * 构造一个新的作用域表达式异常
     *
     * @param message 描述性消息
     */
    public ScopeExpressionException(String message) {
        super(message);
        this.expressionString = null;
        this.position = -1;
    }

    /**
     * 构造一个新的作用域表达式异常
     *
     * @param message 描述性消息
     * @param cause   此异常的根本原因
     */
    public ScopeExpressionException(String message, @Nullable Throwable cause) {
        super(message, cause);
        this.expressionString = null;
        this.position = -1;
    }

    /**
     * 构造一个新的作用域表达式异常
     *
     * @param expressionString 作用域表达式字符串
     * @param message          描述性消息
     */
    public ScopeExpressionException(@Nullable String expressionString, String message) {
        super(message);
        this.expressionString = expressionString;
        this.position = -1;
    }

    /**
     * 构造一个新的作用域表达式异常
     *
     * @param expressionString 作用域表达式字符串
     * @param message          描述性消息
     * @param cause            此异常的根本原因
     */
    public ScopeExpressionException(@Nullable String expressionString, String message, Throwable cause) {
        super(message, cause);
        this.expressionString = expressionString;
        this.position = -1;
    }

    /**
     * 构造一个新的作用域表达式异常
     *
     * @param expressionString 作用域表达式字符串
     * @param position         表达式字符串中出现问题的位置
     * @param message          描述性消息
     */
    public ScopeExpressionException(@Nullable String expressionString, int position, String message) {
        super(message);
        this.expressionString = expressionString;
        this.position = position;
    }

    /**
     * 构造一个新的作用域表达式异常
     *
     * @param expressionString 作用域表达式字符串
     * @param position         表达式字符串中出现问题的位置
     * @param message          描述性消息
     * @param cause            此异常的根本原因
     */
    public ScopeExpressionException(@Nullable String expressionString, int position, String message, Throwable cause) {
        super(message, cause);
        this.expressionString = expressionString;
        this.position = position;
    }

    /**
     * 返回作用域表达式字符串
     */
    public @Nullable String getExpressionString() {
        return expressionString;
    }

    /**
     * 返回作用域表达式字符串中出现问题的位置。
     */
    public int getPosition() {
        return position;
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

    /**
     * 返回此异常的详细描述，包括表达式字符串和位置（如果可用）以及实际的异常消息
     */
    public String toDetailedString() {
        StringBuilder output = new StringBuilder();
        if (this.expressionString != null) {
            output.append("Scope Expression: [")
                    .append(expressionString)
                    .append("]");
            if (this.position >= 0) {
                output.append("@").append(this.position);
            }
            output.append(": ");
            output.append(getSimpleMessage());
            return output.toString();
        }
        else {
            return getSimpleMessage();
        }
    }

    /**
     * 返回异常的简单消息，不包含导致失败的表达式。
     */
    public String getSimpleMessage() {
        return super.getMessage();
    }
}
