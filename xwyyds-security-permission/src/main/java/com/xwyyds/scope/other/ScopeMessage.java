package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

import java.text.MessageFormat;

/**
 * 包含权限作用域表达式可能生成的所有消息
 *
 * <p>每条消息都有一个类型（info、warn、error）和一个代码编号。
 * 测试可以针对特定的代码编号编写，而不是针对特定的文本，
 * 这使得消息文本更容易修改，并且测试可以在不同的区域设置中成功运行。
 *
 * <p>格式化消息时，它将具有以下格式，包含前缀和错误类型：
 */
public enum ScopeMessage {

    TYPE_CONVERSION_ERROR(Kind.ERROR, 1000, "类型转换错误，无法将类型从 {0} 转换成 {1}。"),
    LEX_UNSUPPORTED_SCOPE_ATTRIBUTE(Kind.ERROR, 1001, "不支持的作用域属性名，当前属性名：{0}，仅支持以下属性名：{1}。"),
    LEX_UNSUPPORTED_CONDITION_OPERATOR(Kind.ERROR, 1002, "不支持的条件关系操作符，当前操作符为：{0}，仅支持以下操作符：{1}。"),
    LEX_NUMERIC_LITERAL_ERROR(Kind.ERROR, 1003, "词法分析数字类型的字面量错误，错误的字面量为：{0}。"),
    LEX_QUOTED_STRING_ERROR(Kind.ERROR, 1004, "词法分析错误，未找到匹配的另一个{0}符号。"),
    LEX_UNSUPPORTED_CHARACTER_ERROR(Kind.ERROR, 1005, "词法分析错误，出现不支持的字符,该字符为：{0}。"),
    TOKEN_PARSE_ERROR(Kind.ERROR,1006,"Token解析过程发生错误！具体信息为：{0}"),
    PEEK_KEYWORD_ERROR(Kind.ERROR,1007,"当前Token的类型不是关键字，当前Token的类型为：{0}。"),
    ATTRIBUTE_NOT_BELONG_RESOURCE(Kind.ERROR,1008,"当前作用域属性不属于对应的权限资源，当前属性名为：{0}，对应权限资源的属性有：{1}。"),
    NO_MORE_TOKEN(Kind.ERROR,1009,"已经没有更多Token了!"),
    UNEXPECTED_TOKEN(Kind.ERROR,1010,"不期待的Token类型，当前Token类型为:{0}，期待的Token类型为：{1}。"),
    POPPED_UNEXPECTED_NODE(Kind.ERROR,1011,"pop操作弹出一个不期待的作用域节点类型，期待的节点类型是：{0}，实际节点类型是：{1}。"),
    UNMATCHED_OPERATOR_KIND_ARGS(Kind.ERROR,1012,"不匹配的条件关系操作符参数，当前条件关系操作符：{0}，无法匹配以下条件关系操作符：{1}"),
    LITERAL_PARSING_ERROR(Kind.ERROR,1013,"字面量解析错误，当前Token为：{0}，Token类型为：{1}。"),
    UNMATCHING_LPAREN(Kind.ERROR, 1014,"InlineSet必须以左括号开头，当前Token类型为：{0}。"),
    ADJACENT_DUPLICATE_TOKEN_KIND(Kind.ERROR,1015,"InlineSet中连续出现两个相同的Token，异常内容为：{0}。"),
    UNSUPPORTED_SET_ELEMENT_SEPARATOR(Kind.ERROR,1016,"不支持的集合元素分隔符，当前分隔符为：{0}，支持的分隔符为：{1}。"),
    MISSING_SET_ELEMENT(Kind.ERROR, 1017, "InlineSet集合内部缺失元素，具体内容为：{0}"),
    UNMATCHING_RPAREN(Kind.ERROR, 1018, "未找到匹配的右括号！"),
    BETWEEN_UNMATCHING_AND(Kind.ERROR,1019,"Between解析错误，未找到匹配的AND关键字!"),
    BETWEEN_INTERVAL_VALUE_TYPE_UNMATCHED(Kind.ERROR,1020,"Between区间左右两边的值类型不匹配，左边值类型为：{0}，右边值类型为：{1}。"),
    UNMATCHING_OPERATOR_AFTER_NOT(Kind.ERROR,1021,"解析Not表达式错误，未找到与not匹配的关键字或符号！当前表达式为：{0}"),
    ;

    /**
     * 消息类型
     */
    private final Kind kind;
    /**
     * 消息编码
     */
    private final int code;
    /**
     * 消息模板
     */
    private final String message;

    ScopeMessage(Kind kind, int code, String message) {
        this.kind = kind;
        this.code = code;
        this.message = message;
    }

    /**
     * 生成一个完整的消息，包括前缀，并将插入值应用到消息中。
     *
     * @param inserts 要放入格式化消息中的插入值。
     * @return 格式化的消息
     */
    public String formateMessage(@Nullable Object... inserts) {
        StringBuilder formattedMessage = new StringBuilder();
        formattedMessage.append("SEL").append(this.code);
        if (this.kind == Kind.ERROR) {
            formattedMessage.append('E');
        }
        formattedMessage.append(": ");
        formattedMessage.append(MessageFormat.format(this.message, inserts));
        return formattedMessage.toString();
    }

    /**
     * 消息类型
     */
    public enum Kind {
        INFO,
        WARNING,
        ERROR
    }
}
