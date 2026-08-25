package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

/**
 * Scope EL 相关异常的根异常。它不保存指示问题的硬编码字符串，而是记录一个消息键和消息的插入值。有关所有可能发生的消息的列表，请参见 ScopeMessage。
 */
public class ScopeParseException extends ScopeExpressionException {

    private final ScopeMessage message;

    private final Object[] inserts;

    public ScopeParseException(int position, ScopeMessage message, Object[] inserts) {
        super(null, position, message.formateMessage(inserts));
        this.message = message;
        this.inserts = inserts;
    }

    public ScopeParseException(int position, ScopeMessage message, Object[] inserts, Throwable cause) {
        super(null, position, message.formateMessage(inserts), cause);
        this.message = message;
        this.inserts = inserts;
    }

    public ScopeParseException(@Nullable String expressionString, int position, ScopeMessage message, Object[] inserts) {
        super(expressionString, position, message.formateMessage(inserts));
        this.message = message;
        this.inserts = inserts;
    }

    public ScopeParseException(@Nullable String expressionString, int position, ScopeMessage message, Object[] inserts, Throwable cause) {
        super(expressionString, position, message.formateMessage(inserts), cause);
        this.message = message;
        this.inserts = inserts;
    }

    /**
     * 返回消息代码。
     */
    public ScopeMessage getMessageCode() {
        return this.message;
    }

    /**
     * 返回消息插入值。
     */
    public Object[] getInserts() {
        return this.inserts;
    }
}
