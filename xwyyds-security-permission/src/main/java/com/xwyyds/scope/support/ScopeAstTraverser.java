package com.xwyyds.scope.support;

import com.xwyyds.scope.ScopeNode;
import com.xwyyds.scope.other.ScopeNodeProcessor;
import com.xwyyds.scope.converters.StandardTypeConverter;

/**
 * 作用域抽象语法树遍历者
 */
public abstract class ScopeAstTraverser {

    public static <C, R> R traverse(C context, ScopeNode ast, ScopeNodeProcessor<C, R> processor) {
        StandardTypeConverter converter = new StandardTypeConverter();
        return processor.doWithScopeNode(context, ast);
    }
}
