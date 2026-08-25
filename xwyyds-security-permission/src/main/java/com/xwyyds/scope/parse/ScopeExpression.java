package com.xwyyds.scope.parse;

import com.xwyyds.scope.Scope;
import com.xwyyds.scope.other.ScopeExtractorContext;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.scope.support.ScopeExtractor;

/**
 * 描述一个权限作用域表达式
 */
public class ScopeExpression {

    private final String expression;

    private final AbstractScopeNode ast;

    public ScopeExpression(String expression, AbstractScopeNode ast) {
        this.expression = expression;
        this.ast = ast;
    }

    public String getExpression() {
        return this.expression;
    }

    public AbstractScopeNode getAst() {
        return ast;
    }

    public Scope getScope(ScopeExtractorContext context) {
        ScopeExtractor extractor = new ScopeExtractor();
        return extractor.doWithScopeNode(context, ast);
    }
}
