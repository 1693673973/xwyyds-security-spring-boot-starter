package com.xwyyds.scope.other;

import com.xwyyds.scope.evaluate.ScopeEvaluateContext;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.TypeDescriptor;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public class ExpressionState {

    private final ScopeEvaluateContext context;

    private final TypedValue rootObject;

    private @Nullable Deque<TypedValue> contextObjects;

    public ExpressionState(ScopeEvaluateContext context, TypedValue rootObject) {
        this.context = context;
        this.rootObject = rootObject;
    }

    public ScopeEvaluateContext getContext() {
        return this.context;
    }

    public TypedValue getRootObject() {
        return this.rootObject;
    }

    public void pushContextObject(TypedValue obj) {
        initContextObjects().push(obj);
    }

    public void popContextObject() {
        try {
            initContextObjects().pop();
        } catch (NoSuchElementException exp) {
            throw new IllegalStateException("当前ExpressionState中的contextObjects为空，无法popContextObject");
        }
    }

    private Deque<TypedValue> initContextObjects() {
        if (contextObjects == null) {
            this.contextObjects = new ArrayDeque<>();
        }
        return this.contextObjects;
    }

    public TypedValue getActiveContextObject() {
        if (this.contextObjects == null) {
            return this.rootObject;
        }
        return this.contextObjects.element();
    }

    public Object convertValue(Object value, TypeDescriptor targetTypeDescriptor) {
        TypeConverter typeConverter = this.context.getTypeConverter();
        TypeDescriptor sourceTypeDescripter = TypeDescriptor.forObject(value);

        Object converted;
        if (typeConverter.canConvert(targetTypeDescriptor, sourceTypeDescripter)) {
            converted = typeConverter.convert(value, targetTypeDescriptor, sourceTypeDescripter);
        }
        else {
            throw new ClassCastException();
        }
        return converted;
    }

    public @Nullable Object convertValue(TypedValue value, TypeDescriptor targetTypeDescriptor) {
        Object val = value.getValue();
        return this.context.getTypeConverter().convert(val, TypeDescriptor.forObject(val), targetTypeDescriptor);
    }
}
