package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.TypedValue;

public class LongLiteral extends Literal {

    public LongLiteral(String originalValue, String exprStr, int startPos, int endPos) {
        super(originalValue, exprStr, startPos, endPos);
        this.typedValue = new TypedValue(Long.valueOf(originalValue));
    }

    @Override
    public Class<?> getValueType() {
        return Long.class;
    }
}
