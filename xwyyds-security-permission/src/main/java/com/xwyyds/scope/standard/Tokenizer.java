package com.xwyyds.scope.standard;

import com.xwyyds.scope.*;
import com.xwyyds.scope.other.ScopeMessage;
import com.xwyyds.scope.other.ScopeParseException;
import com.xwyyds.scope.parse.ScopeParserContext;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.*;

public class Tokenizer {

    private static final Set<String> DEFAULT_KEY_WORDS = Set.of("IN", "IS", "OR", "AND", "NOT", "LIKE", "NULL", "BETWEEN", "TRUE", "FALSE");

    private static final byte[] FLAGS = new byte[256];

    private static final byte IS_DIGIT = 0x01;//数字 特指 0-9 的字符

    private static final byte IS_HEXDIGIT = 0x02;//十六进制数字 特指 0-9, A-F, a-f 的字符

    static {
        for (int ch = '0'; ch <= '9'; ch++) {
            FLAGS[ch] |= IS_DIGIT | IS_HEXDIGIT;
        }
        for (int ch = 'A'; ch <= 'F'; ch++) {
            FLAGS[ch] |= IS_HEXDIGIT;
        }
        for (int ch = 'a'; ch <= 'f'; ch++) {
            FLAGS[ch] |= IS_HEXDIGIT;
        }
    }

    /**
     * The original expression string being tokenized.
     *
     * <p>正在进行词法分析的原始表达式字符串。</p>
     */
    private final String expressionString;

    /**
     * The characters of the expression being processed, with a sentinel \0 at the end.
     *
     * <p>正在处理的表达式字符数组，末尾带有哨兵字符 \0。</p>
     */
    private final char[] charsToProcess;//避免检查下一个字符时产生数组越界

    /**
     * Current position in the character array.
     *
     * <p>当前在字符数组中的位置。</p>
     */
    private int pos;

    /**
     * Maximum position (length of charsToProcess).
     *
     * <p>最大位置（charsToProcess 的长度）。</p>
     */
    private final int max;

    /**
     * List of tokens produced by the tokenizer.
     *
     * <p>词法分析器产生的 token 列表。</p>
     */
    private final List<Token> tokens = new ArrayList<>();

    private final @Nullable ScopeParserContext context;

    public Tokenizer(String inputData) {
        this(inputData, null);
    }

    public Tokenizer(String inputData, @Nullable ScopeParserContext context) {
        Assert.notNull(inputData, "input data must not be null");
        this.expressionString = inputData;
        this.charsToProcess = (inputData + "\0").toCharArray();
        this.max = this.charsToProcess.length;
        this.pos = 0;
        this.context = context;
    }

    public List<Token> process() {
        while (this.pos < this.max) {
            char ch = this.charsToProcess[this.pos];
            if (isAlphabetic(ch)) {//是否为字母
                lexIdentifier();//词法分析标识符
            }
            else {
                switch (ch) {
                    case '(':
                        pushCharToken(TokenKind.LPAREN);
                        break;
                    case ')':
                        pushCharToken(TokenKind.RPAREN);
                        break;
                    case '[':
                        pushCharToken(TokenKind.LSQUARE);
                        break;
                    case ']':
                        pushCharToken(TokenKind.RSQUARE);
                        break;
                    case ',':
                        pushCharToken(TokenKind.COMMA);
                        break;
                    case '.':
                        pushCharToken(TokenKind.DOT);
                        break;
                    case '=':
                        if (isTwoCharToken(TokenKind.EQ)) {
                            raiseParseException(this.pos, ScopeMessage.LEX_UNSUPPORTED_CONDITION_OPERATOR, "==", TokenKind.getConditionOperatorNames());
                        }
                        else {
                            pushCharToken(TokenKind.EQ);
                        }
                        break;
                    case '!':
                        if (isTwoCharToken(TokenKind.NE)) {
                            pushPairToken(TokenKind.NE);
                        }
                        else {
                            raiseParseException(this.pos, ScopeMessage.LEX_UNSUPPORTED_CONDITION_OPERATOR, "!", TokenKind.getConditionOperatorNames());
                        }
                        break;
                    case '>':
                        if (isTwoCharToken(TokenKind.GE)) {
                            pushPairToken(TokenKind.GE);
                        }
                        else {
                            pushCharToken(TokenKind.GT);
                        }
                        break;
                    case '<':
                        if (isTwoCharToken(TokenKind.LE)) {
                            pushPairToken(TokenKind.LE);
                        }
                        else {
                            pushCharToken(TokenKind.LT);
                        }
                        break;
                    case '-':
                    case '0':
                    case '1':
                    case '2':
                    case '3':
                    case '4':
                    case '5':
                    case '6':
                    case '7':
                    case '8':
                    case '9':
                        lexNumericLiteral();
                        break;
                    case ' ':
                    case '\t':
                    case '\r':
                    case '\n':
                        // drift over white space
                        // 跳过空白字符
                        this.pos++;
                        break;
                    case '\'':
                        lexQuotedStringLiteral();//词法分析带引号的字符串字面量
                        break;
                    case '\"':
                        lexDoubleQuotedStringLiteral();
                        break;
                    case 0:
                        // hit sentinel at end of value
                        // 到达值的结束哨兵字符
                        this.pos++;  // will take us to the end
                        break;
                    default:
                        raiseParseException(this.pos, ScopeMessage.LEX_UNSUPPORTED_CHARACTER_ERROR, ch);
                }
            }

        }
        return this.tokens;
    }

    private void lexDoubleQuotedStringLiteral() {
        int start = this.pos;
        boolean terminated = false;
        while (!terminated) {
            this.pos++;
            char ch = this.charsToProcess[this.pos];
            if (ch == '"') {
                // may not be the end if the char after is also a "
                // 如果后面一个字符也是 "，则可能不是结束
                if (this.charsToProcess[this.pos + 1] == '"') {
                    this.pos++;  // skip over that too, and continue
                    // 跳过这个字符，继续处理
                }
                else {
                    terminated = true;
                }
            }
            if (isExhausted()) {
                raiseParseException(start, ScopeMessage.LEX_QUOTED_STRING_ERROR, "{\"}");
            }
        }
        this.pos++;
        this.tokens.add(new Token(TokenKind.LITERAL_STRING, subarray(start, this.pos), start, this.pos));
    }

    private void lexQuotedStringLiteral() {//词法分析带引号的字符串字面量
        int start = this.pos;
        boolean terminated = false;
        while (!terminated) {
            this.pos++;
            char ch = this.charsToProcess[this.pos];
            if (ch == '\'') {
                // may not be the end if the char after is also a '
                // 如果后面一个字符也是 '，则可能不是结束
                if (this.charsToProcess[this.pos + 1] == '\'') {
                    this.pos++;  // skip over that too, and continue
                    // 跳过这个字符，继续处理
                }
                else {
                    terminated = true;
                }
            }
            if (isExhausted()) {
                raiseParseException(start, ScopeMessage.LEX_QUOTED_STRING_ERROR, "{'}");
            }
        }
        this.pos++;
        this.tokens.add(new Token(TokenKind.LITERAL_STRING, subarray(start+1, this.pos-1), start+1, this.pos-1));
    }

    private void lexNumericLiteral() {
        boolean isReal = false;
        int start = this.pos;
        char ch = this.charsToProcess[this.pos];
        //检查是不是负数
        if (ch == '-' && isDigit(this.charsToProcess[start + 1])) {
            this.pos++;
        }

        // real numbers must have leading digits
        // 实数必须有前导数字

        // Consume first part of number
        // 如果第一位不是0，则消耗数字的第一部分
        if (ch != 0) {
            do {
                this.pos++;
            } while (isDigit(this.charsToProcess[this.pos]));
        }
        else {
            this.pos++;
        }


        // a '.' indicates this number is a real
        // '.' 表示这是一个实数
        ch = this.charsToProcess[this.pos];
        if (ch == '.') {
            isReal = true;
            // carry on consuming digits
            // 继续消耗数字
            do {
                this.pos++;
            } while (isDigit(this.charsToProcess[this.pos]));
        }
        int endOfNumber = this.pos;

        // Is it a long ?
        // 是否是 long 类型？
        if (isChar('L', 'l')) {
            if (isReal) {  // 3.4L - not allowed
                raiseParseException(this.pos, ScopeMessage.LEX_NUMERIC_LITERAL_ERROR, Arrays.toString(subarray(start, endOfNumber)));
            }
            pushIntToken(subarray(start, endOfNumber), true, start, endOfNumber);
            this.pos++;
        }
        else {
            ch = this.charsToProcess[this.pos];
            boolean isFloat = false;
            if (isFloatSuffix(ch)) {
                isReal = true;
                isFloat = true;
                endOfNumber = ++this.pos;
            }
            else if (isDoubleSuffix(ch)) {
                isReal = true;
                endOfNumber = ++this.pos;
            }
            if (isReal) {
                pushRealToken(subarray(start, endOfNumber), isFloat, start, endOfNumber);
            }
            else {
                pushIntToken(subarray(start, endOfNumber), false, start, endOfNumber);
            }
        }
    }

    private void pushRealToken(char[] data, boolean isFloat, int start, int end) {
        if (isFloat) {
            this.tokens.add(new Token(TokenKind.LITERAL_REAL_FLOAT, data, start, end));
        }
        else {
            this.tokens.add(new Token(TokenKind.LITERAL_REAL, data, start, end));
        }
    }

    private void pushIntToken(char[] data, boolean isLong, int start, int end) {
        if (isLong) {
            this.tokens.add(new Token(TokenKind.LITERAL_LONG, data, start, end));
        }
        else {
            this.tokens.add(new Token(TokenKind.LITERAL_INT, data, start, end));
        }
    }


    private void lexIdentifier() {//词法分析标识符
        int start = this.pos;
        do {
            this.pos++;
        } while (isIdentifier(this.charsToProcess[this.pos]));
        char[] subarray = subarray(start, this.pos);

        if (subarray.length == 2 || subarray.length == 3 || subarray.length == 4 || subarray.length == 7) {
            String asString = new String(subarray).toUpperCase(Locale.ROOT);//Locale区域
            if (DEFAULT_KEY_WORDS.contains(asString)) {
                this.tokens.add(new Token(TokenKind.valueOf(asString), subarray, start, this.pos));
                return;
            }
        }

        //检查该标识符是否包含在属性名里面
//        if (context != null) {
//            ResourceAttributes resourceAttributes = context.getResourceAttributes();
//            String name = String.valueOf(subarray);
//            if (!resourceAttributes.contains(name)) {
//                raiseParseException(this.pos, ScopeMessage.LEX_UNSUPPORTED_SCOPE_ATTRIBUTE, name, resourceAttributes);
//            }
//        }

        this.tokens.add(new Token(TokenKind.IDENTIFIER, subarray, start, this.pos));
    }

    /**
     * Check if this might be a two character token.
     *
     * <p>检查这是否可能是双字符 token。</p>
     */
    private boolean isTwoCharToken(TokenKind kind) {
        return (kind.tokenChars.length == 2 && this.charsToProcess[this.pos] == kind.tokenChars[0] && this.charsToProcess[this.pos + 1] == kind.tokenChars[1]);
    }

    /**
     * Push a token of just one character in length.
     *
     * <p>推送一个单字符长度的 token。</p>
     */
    private void pushCharToken(TokenKind kind) {
        this.tokens.add(new Token(kind, this.pos, this.pos + 1));
        this.pos++;
    }

    /**
     * Push a token of two characters in length.
     *
     * <p>推送一个双字符长度的 token。</p>
     */
    private void pushPairToken(TokenKind kind) {
        this.tokens.add(new Token(kind, this.pos, this.pos + 2));
        this.pos += 2;
    }

    private void pushOneCharOrTwoCharToken(TokenKind kind, int pos, char[] data) {
        this.tokens.add(new Token(kind, data, pos, pos + kind.getLength()));
    }

    private char[] subarray(int start, int end) {
        return Arrays.copyOfRange(this.charsToProcess, start, end);
    }


    //标识符仅为字母加数字
    private boolean isIdentifier(char ch) {
        return isAlphabetic(ch) || isDigit(ch) || ch == '_';//DOT_ESCAPED转义点
    }

    //检查当前字符是否为 字符a 或 字符b。
    private boolean isChar(char a, char b) {
        char ch = this.charsToProcess[this.pos];
        return ch == a || ch == b;
    }

    //是否为指数字符
    private boolean isExponentChar(char ch) {
        return ch == 'e' || ch == 'E';
    }

    //是否为单精度浮点后缀
    private boolean isFloatSuffix(char ch) {
        return ch == 'f' || ch == 'F';
    }

    //是否为双精度浮点后缀
    private boolean isDoubleSuffix(char ch) {
        return ch == 'd' || ch == 'D';
    }

    //是否为数字
    private boolean isDigit(char ch) {
        if (ch > 255) {
            return false;
        }
        return (FLAGS[ch] & IS_DIGIT) != 0;
    }

    // 除了包含所有 Letter 字符，还额外包含一些数字形式的字母符号（如罗马数字、圆圈数字等）
    // 以及其他特定语言中被视为“字母性”的字符。
    private boolean isAlphabetic(char ch) {
        return Character.isLetter(ch);//字母
    }

    //是否已穷尽
    private boolean isExhausted() {
        return (this.pos == this.max - 1);
    }

    private void raiseParseException(int position, ScopeMessage message, Object... inserts) {
        throw new ScopeParseException(this.expressionString, position, message, inserts);
    }


}
