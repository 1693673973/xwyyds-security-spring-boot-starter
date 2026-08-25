package com.xwyyds.scope.ast;



public class StringLiteral extends Literal {

    public StringLiteral(String originalValue,String exprStr, int startPos, int endPos) {
        super(originalValue, exprStr, startPos, endPos);
    }

    @Override
    public Class<?> getValueType() {
        return String.class;
    }

}
