package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.util.ObjectUtils;

public class TypedValue {

    public static final TypedValue NULL = new TypedValue(null);

    private final @Nullable Object value;

    private @Nullable TypeDescriptor typeDescriptor;

    public TypedValue(Object value) {
        this.value = value;
        this.typeDescriptor = null;
    }

    public TypedValue(@Nullable Object value, @Nullable TypeDescriptor typeDescriptor) {
        this.value = value;
        this.typeDescriptor = typeDescriptor;
    }

    public @Nullable Object getValue() {
        return this.value;
    }

    public @Nullable TypeDescriptor getTypeDescriptor() {
        TypeDescriptor typeDescriptor = this.typeDescriptor;
        if (typeDescriptor == null) {
            typeDescriptor = TypeDescriptor.forObject(value);
            this.typeDescriptor = typeDescriptor;
        }
        return typeDescriptor;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof TypedValue that &&
                ObjectUtils.nullSafeEquals(this.value, that.value) &&
                (this.typeDescriptor == null && that.getTypeDescriptor() == null ||
                        ObjectUtils.nullSafeEquals(this.typeDescriptor, that.getTypeDescriptor())));
    }

    @Override
    public int hashCode() {
        return ObjectUtils.nullSafeHash(this.value);
    }

    @Override
    public String toString() {
        return "TypedValue: '" + this.value + "' of [" + getTypeDescriptor() + "]";
    }
}
