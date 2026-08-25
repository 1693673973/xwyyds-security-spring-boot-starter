package com.xwyyds.scope.support;

import com.xwyyds.scope.other.PropertyAccessor;
import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import com.xwyyds.scope.other.TypedValue;
import org.jspecify.annotations.Nullable;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ReflectivePropertyAccessor implements PropertyAccessor {
    @Override
    public boolean canRead(ScopeEvaluateContext context, @Nullable Object target, String propertyName) {
        if (target == null) {
            return false;
        }
        Class<?> type = target instanceof Class<?> ? (Class<?>) target : target.getClass();
//        Method method = findGetterForProperty(target, propertyName, type);
//        if (method != null) {
//            //缓存相关数据
//            return true;
//        }
//        else {
        Field field = findField(target, propertyName, type);
        if (field != null) {
            //缓存相关数据
            return true;
        }
//        }
        return false;
    }

    private Field findField(@Nullable Object target, String propertyName, Class<?> clazz) {
        Field[] fields = clazz.getFields();
        for (Field field : fields) {
            if (field.getName().equals(propertyName)) {
                return field;
            }
        }
        return null;
    }

    private Method findGetterForProperty(@Nullable Object target, String propertyName, Class<?> type) {

        return null;
    }

    @Override
    public TypedValue read(ScopeEvaluateContext context, @Nullable Object target, String propertyName) {
        if (target == null) {
            return TypedValue.NULL;
        }

        Class<?> type = target instanceof Class<?> ? (Class<?>) target : target.getClass();
        Field field = findField(target, propertyName, type);
        if (field != null) {
            try {
                ReflectionUtils.makeAccessible(field);
                Object value = field.get(target);
                return new TypedValue(value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException();
    }

    @Override
    public Class<?> @Nullable [] getSpecificTargetClasses() {
        return null;
    }
}
