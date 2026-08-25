package com.xwyyds.scope.support;

import com.xwyyds.scope.other.PropertyAccessor;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.TypedValue;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public class MapAccessor implements PropertyAccessor {

    @Override
    public boolean canRead(ScopeEvaluateContext context, @Nullable Object target, String propertyName) {
        return target instanceof Map<?, ?> map && map.containsKey(propertyName);
    }

    @Override
    public TypedValue read(ScopeEvaluateContext context, @Nullable Object target, String propertyName) {
        Map<?, ?> map = (Map<?, ?>) target;
        Object value = map.get(propertyName);
        if (value == null && !map.containsKey(propertyName)) {
            throw new IllegalArgumentException();
        }
        return new TypedValue(value);
    }

    @Override
    public Class<?> @Nullable [] getSpecificTargetClasses() {
        return new Class<?>[]{Map.class};
    }
}
