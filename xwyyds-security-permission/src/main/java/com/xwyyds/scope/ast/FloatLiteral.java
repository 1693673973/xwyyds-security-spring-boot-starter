package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.TypedValue;

public class FloatLiteral extends Literal {

    public FloatLiteral(String originalValue, String exprStr, int startPos, int endPos) {
        super(originalValue, exprStr, startPos, endPos);
        super.typedValue = new TypedValue(Float.parseFloat(originalValue));
    }

    @Override
    public Class<?> getValueType() {
        return Float.class;
    }
}
