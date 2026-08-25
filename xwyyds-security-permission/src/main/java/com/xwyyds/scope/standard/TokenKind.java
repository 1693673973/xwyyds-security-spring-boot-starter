package com.xwyyds.scope.standard;


import java.util.Arrays;
import java.util.List;

/**
 * Token Kinds.
 *
 * <p>令牌类型。</p>
 *
 * @author Andy Clement
 * @since 3.0
 */
public enum TokenKind {

    // ordered by priority - operands first
    // 按优先级排序 - 操作数优先

    LITERAL_INT,

    LITERAL_LONG,

    LITERAL_STRING,

    LITERAL_REAL,

    LITERAL_REAL_FLOAT,

    IDENTIFIER,

    LPAREN("("),

    RPAREN(")"),

    RSQUARE("]"),

    LSQUARE("["),

    COMMA(","),

    DOT("."),

    GE(">="),

    GT(">"),

    LE("<="),

    LT("<"),

    EQ("="),

    NE("!="),

    IS("is"),

    NOT("not"),

    LIKE("like"),

    BETWEEN("between"),

    IN("in"),

    TRUE("true"),

    FALSE("false"),

    OR("or"),

    AND("and"),

    NULL("null"),
    ;


    final char[] tokenChars;

    /**
     * Is there more to this token than simply the kind.
     *
     * <p>此令牌除了类型之外是否还有更多内容（有效负载）。
     */
    private final boolean hasPayload;


    TokenKind(String tokenString) {
        this.tokenChars = tokenString.toCharArray();
        this.hasPayload = (this.tokenChars.length == 0);
    }

    TokenKind() {
        this("");
    }


    public boolean isNumericConditionOperator() {
        return switch (this) {
            case GE, GT, LE, LT, EQ, NE -> true;
            default -> false;
        };
    }

    public boolean isConditionOperator() {
        return switch (this) {
            case GE, GT, LE, LT, EQ, NE, IS, NOT, IN, LIKE, BETWEEN -> true;
            default -> false;
        };
    }

    public boolean isLiteral() {
        return switch (this) {
            case LITERAL_INT, LITERAL_LONG, LITERAL_STRING, LITERAL_REAL_FLOAT, LITERAL_REAL -> true;
            default -> false;
        };
    }


    @Override
    public String toString() {
        return (name() + (this.tokenChars.length != 0 ? "(" + new String(this.tokenChars) + ")" : ""));
    }

    public boolean hasPayload() {
        return this.hasPayload;
    }

    public int getLength() {
        return this.tokenChars.length;
    }

    public static List<String> getConditionOperatorNames() {
        return Arrays.stream(values())
                .filter(TokenKind::isConditionOperator)
                .map(TokenKind::name)
                .toList();
    }

}