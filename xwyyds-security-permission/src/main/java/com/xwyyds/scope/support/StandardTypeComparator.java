package com.xwyyds.scope.support;

import com.xwyyds.scope.other.TypeComparator;
import org.jspecify.annotations.Nullable;
import org.springframework.util.ClassUtils;
import org.springframework.util.NumberUtils;

import java.math.BigDecimal;
import java.math.BigInteger;

public class StandardTypeComparator implements TypeComparator {

    public static final StandardTypeComparator INSTANCE = new StandardTypeComparator();

    @Override
    public boolean canCompare(@Nullable Object current, @Nullable Object target) {
        if (current == null || target == null) {
            return true;
        }

        if (current instanceof Number && target instanceof Number) {
            return true;
        }

        if (current instanceof Comparable<?> && target instanceof Comparable<?>) {
            Class<?> ancestor = ClassUtils.determineCommonAncestor(current.getClass(), target.getClass());
            return ancestor != null && ancestor.isAssignableFrom(target.getClass());
        }

        return false;
    }

    @Override
    public int compare(@Nullable Object current, @Nullable Object target) {
        // If one is null, check if the other is
        // 如果其中一个是 null，检查另一个
        if (current == null) {
            return (target == null ? 0 : -1);
        }
        else if (target == null) {
            return 1;  // left cannot be null at this point 此时 left 不可能为 null
        }

        // Basic number comparisons
        // 基本数字比较
        if (current instanceof Number leftNumber && target instanceof Number rightNumber) {
            if (leftNumber instanceof BigDecimal || rightNumber instanceof BigDecimal) {
                BigDecimal leftBigDecimal = NumberUtils.convertNumberToTargetClass(leftNumber, BigDecimal.class);
                BigDecimal rightBigDecimal = NumberUtils.convertNumberToTargetClass(rightNumber, BigDecimal.class);
                return leftBigDecimal.compareTo(rightBigDecimal);
            }
            else if (leftNumber instanceof Double || rightNumber instanceof Double) {
                return Double.compare(leftNumber.doubleValue(), rightNumber.doubleValue());
            }
            else if (leftNumber instanceof Float || rightNumber instanceof Float) {
                return Float.compare(leftNumber.floatValue(), rightNumber.floatValue());
            }
            else if (leftNumber instanceof BigInteger || rightNumber instanceof BigInteger) {
                BigInteger leftBigInteger = NumberUtils.convertNumberToTargetClass(leftNumber, BigInteger.class);
                BigInteger rightBigInteger = NumberUtils.convertNumberToTargetClass(rightNumber, BigInteger.class);
                return leftBigInteger.compareTo(rightBigInteger);
            }
            else if (leftNumber instanceof Long || rightNumber instanceof Long) {
                return Long.compare(leftNumber.longValue(), rightNumber.longValue());
            }
            else if (leftNumber instanceof Integer || rightNumber instanceof Integer) {
                return Integer.compare(leftNumber.intValue(), rightNumber.intValue());
            }
            else if (leftNumber instanceof Short || rightNumber instanceof Short) {
                return Short.compare(leftNumber.shortValue(), rightNumber.shortValue());
            }
            else if (leftNumber instanceof Byte || rightNumber instanceof Byte) {
                return Byte.compare(leftNumber.byteValue(), rightNumber.byteValue());
            }
            else {
                // Unknown Number subtype -> best guess is double multiplication
                // 未知的 Number 子类型 -> 最佳猜测是 double 乘法
                return Double.compare(leftNumber.doubleValue(), rightNumber.doubleValue());
            }
        }

        try {
            if (current instanceof Comparable comparable) {
                return comparable.compareTo(target);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        throw new RuntimeException();
    }
}
