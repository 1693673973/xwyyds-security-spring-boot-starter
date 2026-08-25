package com.xwyyds.scope.ast;

public class NullLiteral extends Literal {

    public NullLiteral(String exprStr, int startPos, int endPos) {
        super("null",  exprStr, startPos, endPos);
    }

    @Override
    public Class<?> getValueType() {
        return null;
    }
}
