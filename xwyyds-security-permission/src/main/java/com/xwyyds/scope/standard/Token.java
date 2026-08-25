package com.xwyyds.scope.standard;

import org.jspecify.annotations.Nullable;
import org.springframework.util.ObjectUtils;

/**
 * 描述一个词元
 */
public class Token {

    final TokenKind kind;

    final @Nullable String data;

    final int startPos;

    final int endPos;

    Token(TokenKind tokenKind, int startPos, int endPos) {
        this(tokenKind, null, startPos, endPos);
    }

    Token(TokenKind kind, char @Nullable [] tokenData, int startPos, int endPos) {
        this.kind = kind;
        this.data = (tokenData != null ? new String(tokenData) : null);
        this.startPos = startPos;
        this.endPos = endPos;
    }


    public TokenKind getKind() {
        return this.kind;
    }

    public boolean isNumericConditionOperator() {
        return this.kind.isNumericConditionOperator();
    }

    public boolean isLiteral(){
        return this.kind.isLiteral();
    }

    public Token asToken(TokenKind tokenKind) {
        return new Token(tokenKind, this.startPos, this.endPos);
    }

    public String stringValue() {
        return (this.data != null ? this.data : "");
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof Token that && this.kind == that.kind && ObjectUtils.nullSafeEquals(this.data, that.data));
    }

    @Override
    public int hashCode() {
        return ObjectUtils.nullSafeHash(this.kind, this.data);
    }
}
