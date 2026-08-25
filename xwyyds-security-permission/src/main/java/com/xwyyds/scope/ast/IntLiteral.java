package com.xwyyds.scope.ast;


import com.xwyyds.scope.other.TypedValue;

public class IntLiteral extends Literal {

    public IntLiteral(String originalValue, String exprStr, int startPos, int endPos) {
        super(originalValue, exprStr, startPos, endPos);
        super.typedValue = new TypedValue(Integer.valueOf(originalValue));
    }

    @Override
    public Class<?> getValueType() {
        return Integer.class;
    }

}
