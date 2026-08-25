package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.TypedValue;

public class RealLiteral extends Literal {

    public RealLiteral(String originalValue, String exprStr, int startPos, int endPos) {
        super(originalValue, exprStr, startPos, endPos);
//        this.typedValue = new TypedValue(Double.parseDouble(originalValue));
    }

    @Override
    public Class<?> getValueType() {
        return Double.class;
    }
}
