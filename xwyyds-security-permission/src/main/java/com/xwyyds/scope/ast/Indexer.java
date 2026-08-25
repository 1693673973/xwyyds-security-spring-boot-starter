package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.ExpressionState;
import com.xwyyds.scope.other.ScopeEvaluateException;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.TypeDescriptor;

import java.util.List;
import java.util.Map;

public class Indexer extends AbstractScopeNode {

    private @Nullable IndexedType indexType;

    public Indexer(String rootExprStr, int startPos, int endPos, AbstractScopeNode @Nullable ... operands) {
        super(rootExprStr, startPos, endPos, operands);
    }

    @Override
    public TypedValue getValueInternal(ExpressionState state) throws ScopeEvaluateException {
        TypedValue contextObject = state.getActiveContextObject();
        Object target = contextObject.getValue();
        TypeDescriptor targetTypeDescriptor = TypeDescriptor.forObject(target);

        Object index = getChild(0).getValue(state);

        if (target.getClass().isArray()) {
            int intIndex = convertIndexToInt(state, index);
            this.indexType = IndexedType.ARRAY;
            return new TypedValue(getIndexingValueFromArray(target, intIndex), targetTypeDescriptor);
        }

        if (target instanceof Map<?, ?> map) {
            Object key = index;
            TypeDescriptor mapKeyTypeDescriptor = targetTypeDescriptor.getMapKeyTypeDescriptor();
            if (mapKeyTypeDescriptor != null) {
                key = state.convertValue(key, mapKeyTypeDescriptor);
            }
            this.indexType = IndexedType.MAP;
            return new TypedValue(map.get(key), targetTypeDescriptor);
        }
        if (target instanceof List<?> list) {
            int intIndex = convertIndexToInt(state, index);
            this.indexType = IndexedType.LIST;
            return new TypedValue(list.get(intIndex), targetTypeDescriptor);
        }

        throw new ScopeEvaluateException("");
    }

    private Object getIndexingValueFromArray(Object array, int index) {
        Class<?> arrayComponentType = array.getClass().getComponentType();
        if (arrayComponentType == boolean.class) {
            boolean[] booleans = (boolean[]) array;
            checkAccess(booleans.length, index);
            return booleans[index];
        }
        else if (arrayComponentType == byte.class) {
            byte[] bytes = (byte[]) array;
            checkAccess(bytes.length, index);
            return bytes[index];
        }
        else if (arrayComponentType == char.class) {
            char[] chars = (char[]) array;
            checkAccess(chars.length, index);
            return chars[index];
        }
        else if (arrayComponentType == double.class) {
            double[] doubles = (double[]) array;
            checkAccess(doubles.length, index);
            return doubles[index];
        }
        else if (arrayComponentType == float.class) {
            float[] floats = (float[]) array;
            checkAccess(floats.length, index);
            return floats[index];
        }
        else if (arrayComponentType == int.class) {
            int[] ints = (int[]) array;
            checkAccess(ints.length, index);
            return ints[index];
        }
        else if (arrayComponentType == long.class) {
            long[] longs = (long[]) array;
            checkAccess(longs.length, index);
            return longs[index];
        }
        else if (arrayComponentType == short.class) {
            short[] shorts = (short[]) array;
            checkAccess(shorts.length, index);
            return shorts[index];
        }
        else {
            Object[] objects = (Object[]) array;
            checkAccess(objects.length, index);
            return objects[index];
        }

    }

    private void checkAccess(int arrayLength, int index) {
        if (index >= arrayLength) {
            throw new ScopeEvaluateException("");
        }
    }

    private int convertIndexToInt(ExpressionState state, Object index) {
        return (Integer) state.convertValue(index, TypeDescriptor.valueOf(Integer.class));
    }


    private enum IndexedType {
        MAP,
        LIST,
        ARRAY
    }


}
