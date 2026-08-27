package com.xwyyds.scope.parse;

import com.xwyyds.scope.other.ScopeParseException;
import jakarta.annotation.Nullable;

/**
 * 权限作用域表达式解析者
 */
public interface ScopeExpressionParser {
    /**
     * 解析权限作用域表达式
     *
     * @param expressionString 待解析的权限作用域表达式字符串
     * @return 已解析的权限作用域表达式
     * @throws ScopeParseException 如果解析过程中发生错误
     */
    ScopeExpression parseExpression(String expression) throws ScopeParseException;

    /**
     * 根据上下文解析权限作用域表达式
     *
     * @param expressionString 待解析的权限作用域表达式字符串
     * @param context          权限作用域解析上下文
     * @return 已解析的权限作用域表达式
     * @throws ScopeParseException 如果解析过程中发生错误
     */
    ScopeExpression parseExpression(String expression,@Nullable ScopeParserContext context) throws ScopeParseException;

}
