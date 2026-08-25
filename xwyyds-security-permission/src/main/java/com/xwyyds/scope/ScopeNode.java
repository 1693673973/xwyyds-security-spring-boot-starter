package com.xwyyds.scope;


import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import org.jspecify.annotations.Nullable;


public interface ScopeNode {

    /**
     * 获取给定索引位置的子节点
     */
    ScopeNode getChild(int index);

    /**
     * 类型安全的方式，获取给定索引处的子节点
     */
    <T extends ScopeNode> T getChild(int index, Class<T> expectedType);

    int getChildCount();

    @Nullable Object getValue(ExpressionState state) throws ScopeEvaluateException;

    TypedValue getTypedValue(ExpressionState state) throws ScopeEvaluateException;

    /**
     * 判断给定的数据是否满足作用域条件
     *
     * @param attributeMapping 给定一组数据，其中{@code key}为属性名，{@code value}为属性值
     * @return 如果该数据满足作用域条件，则返回{@code true}
     */
    default boolean matches(ResourceProperties properties) {
        return matches(properties, null);
    }

    /**
     * 判断给定的数据是否满足作用域条件
     *
     * @param attributeMapping 给定一组数据，其中{@code key}为属性名，{@code value}为属性值
     * @param context          作用域求值上下文
     * @return 如果该数据满足作用域条件，则返回{@code true}
     */
    default boolean matches(ResourceProperties properties, @Nullable ScopeEvaluateContext context) {
        return false;
    }
}
