package com.xwyyds.scope.ast;

import com.xwyyds.scope.other.TypedValue;

public class BooleanLiteral extends Literal {

    public BooleanLiteral(boolean value) {
        super();
        super.typedValue = new TypedValue(value);
    }

    public BooleanLiteral(String originalValue, String exprStr, int startPos, int endPos) {
        super(originalValue, exprStr, startPos, endPos);
        super.typedValue = new TypedValue(Boolean.parseBoolean(originalValue));
    }

    @Override
    public Class<?> getValueType() {
        return Boolean.class;
    }

    public BooleanLiteral negate() {
        Boolean value = (Boolean) getValue();
        return new BooleanLiteral(!value);
    }
}
