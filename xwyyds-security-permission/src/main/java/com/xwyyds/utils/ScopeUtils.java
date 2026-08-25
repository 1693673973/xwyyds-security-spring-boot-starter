package com.xwyyds.utils;


import com.xwyyds.scope.support.StandardTypeComparator;
import com.xwyyds.scope.other.TypeConverter;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.ast.*;
import com.xwyyds.scope.converters.StandardTypeConverter;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.springframework.core.convert.TypeDescriptor;

import java.util.Set;
import java.util.stream.Collectors;


public abstract class ScopeUtils {

    private static final TypeConverter converter = new StandardTypeConverter();

    private ScopeUtils() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>> T convert(Object source, Class<?> targetType) {
        TypeDescriptor sourceTypeDescriptor = TypeDescriptor.forObject(source);
        TypeDescriptor targetTypeDescriptor = TypeDescriptor.valueOf(targetType);
        if (converter.canConvert(sourceTypeDescriptor, targetTypeDescriptor)) {
            return (T) converter.convert(source, sourceTypeDescriptor, targetTypeDescriptor);
        }
        throw new ClassCastException("无法转换源类型 " + sourceTypeDescriptor + " 到 " + targetTypeDescriptor);
    }


    public static <T extends Comparable<T>> int compare(Object source, Object target) {
        return StandardTypeComparator.INSTANCE.compare(source, target);
    }

    public static AbstractScopeNode getAttribute(ConditionOperator conditionOperator) {
        if (conditionOperator instanceof Not node) {
            return node.getOperand().getChild(0, AbstractScopeNode.class);
        }
        return conditionOperator.getChild(0, AbstractScopeNode.class);
    }

    public static Object getLiteralValue(ConditionOperator conditionOperator,Class<?> valueType) {
        Literal literal;
        if (conditionOperator instanceof Not node) {
            literal = node.getOperand().getChild(1, Literal.class);
        }
        else {
            literal = conditionOperator.getChild(1, Literal.class);
        }
        return getValueFromLiteral(literal,valueType);
    }

    public static Set<?> getValuesFromInlineSet(InlineSet inlineSet,Class<?> valueType) {
        return inlineSet.getValues().stream()
                .map(literal -> getValueFromLiteral(literal,valueType))
                .collect(Collectors.toSet());
    }

    public static Object getValueFromLiteral(Literal literal,Class<?> valueType) {
        Object value = literal.getValue();
        if (value == null) {
            Object converted = convert(literal.getOriginalValue(), valueType);
            literal.setTypedValue(new TypedValue(converted));
            return converted;
        }
        return value;
    }
}
