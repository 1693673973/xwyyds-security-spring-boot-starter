package com.xwyyds.scope.ast;

import com.xwyyds.scope.*;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.PropertyAccessor;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;

public class PropertyReference extends AbstractScopeNode {

    private final String name;

    private final Class<?> valueType;

    private @Nullable PropertyAccessor cachedPropertyAccessor;

    public PropertyReference(String propertyName,Class<?> valueType, String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super(rootExprStr, startPos, endPos, operands);
        this.name = propertyName;
        this.valueType = valueType;
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        return getValueInternal(state.getActiveContextObject(), state.getContext());
    }

    private TypedValue getValueInternal(TypedValue contextObject, ScopeEvaluateContext context) {
        return readProperty(contextObject, context, this.name);
    }

    private TypedValue readProperty(TypedValue contextObject, ScopeEvaluateContext context, String propertyName) {
        final Object originalTarget = contextObject.getValue();
        Object target = originalTarget;

        PropertyAccessor accessorToUse = this.cachedPropertyAccessor;
        if (accessorToUse != null) {
            if (accessorToUse.canRead(context, target, propertyName)) {
                return accessorToUse.read(context, target, propertyName);
            }
            this.cachedPropertyAccessor = null;
        }
        //TODO 优化点：没必要遍历每个 PropertyAccessor
        for (PropertyAccessor accessor : context.getPropertyAccessors()) {
            if (accessor.canRead(context, target, propertyName)) {
                TypedValue result = accessor.read(context, target, propertyName);
                this.cachedPropertyAccessor = accessor;
                return result;
            }
        }

        throw new ScopeEvaluateException("");
    }

    public String getName() {
        return name;
    }

    public Class<?> getValueType() {
        return this.valueType;
    }
}
