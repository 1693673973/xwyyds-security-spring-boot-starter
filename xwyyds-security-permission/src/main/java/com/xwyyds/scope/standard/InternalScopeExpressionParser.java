package com.xwyyds.scope.standard;

import com.xwyyds.scope.*;
import com.xwyyds.scope.ast.*;
import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.other.ScopeMessage;
import com.xwyyds.scope.other.ScopeParseException;
import com.xwyyds.scope.parse.ScopeExpression;
import com.xwyyds.scope.parse.ScopeExpressionParser;
import com.xwyyds.scope.parse.ScopeParserContext;
import com.xwyyds.scope.support.AbstractScopeNode;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.*;

/**
 * 内部的作用域表达式解析者
 */
public class InternalScopeExpressionParser implements ScopeExpressionParser {


    // For rules that build nodes, they are stacked here for return
    // 对于构建节点的规则，它们堆叠在此处以供返回
    private final Deque<AbstractScopeNode> constructedNodes = new ArrayDeque<>();

    // The expression being parsed
    // 正在被解析的表达式
    private String expressionString = "";

    // The token stream constructed from that expression string
    // 从该表达式字符串构建的令牌流
    private List<Token> tokenStream = Collections.emptyList();

    // length of a populated token stream
    // 填充的令牌流的长度
    private int tokenStreamLength;

    // Current location in the token stream when processing tokens
    // 处理令牌时在令牌流中的当前位置
    private int tokenStreamPointer;

    //当前作用域解析上下文
    private @Nullable ScopeParserContext context;


    @Override
    public ScopeExpression parseExpression(String expressionString) throws ScopeParseException {
        return parseExpression(expressionString, null);
    }

    @Override
    public ScopeExpression parseExpression(String expressionString, @Nullable ScopeParserContext context) throws ScopeParseException {
        Assert.notNull(expressionString, "expressionString must not be null");
        this.expressionString = expressionString;
        Tokenizer tokenizer = new Tokenizer(expressionString, context);
        this.tokenStream = tokenizer.process();
        this.tokenStreamLength = tokenStream.size();
        this.tokenStreamPointer = 0;
        this.constructedNodes.clear();
        this.context = context;
        AbstractScopeNode ast = eatExpression();

        return new ScopeExpression(expressionString, ast);
    }

    /**
     * 解析整个表达式，先去解析{@code or}作用域节点
     */
    private AbstractScopeNode eatExpression() {
        return eatConnectionOrExpression();
    }

    /**
     * 解析{@code or}表达式的过程中，先解析{@code or}左侧，后解析{@code or}右侧的{@code and}作用域节点。
     * <p>如果有多个{@code or}，继续解析后面的{@code and}作用域节点，循环处理。
     */
    private AbstractScopeNode eatConnectionOrExpression() {
        AbstractScopeNode expr = eatConnectionAndExpression();
        while (peekToken(TokenKind.OR)) {
            Token t = takeToken();
            expr = new OrConnector(expressionString, t.startPos, t.endPos, expr, eatConnectionAndExpression());
        }
        return expr;
    }


    /**
     * 解析{@code and}表达式。
     * <p>先解析{@code and}左侧的条件关系表达式，后解析{@code and}右侧的条件关系表达式。
     * <p>如果有多个{@code and}，继续解析后面的条件关系表达式。
     */
    private AbstractScopeNode eatConnectionAndExpression() {
        AbstractScopeNode expr = eatConditionRelationalExpression();
        while (peekToken(TokenKind.AND)) {
            Token t = takeToken();
            expr = new AndConnector(expressionString, t.startPos, t.endPos, expr, eatConditionRelationalExpression());
        }
        return expr;
    }


    /**
     * 解析条件关系表达式
     * <p>可能有如下情况：
     * <ol>
     *     <li>not ( id > 10)  或 (id > 10)
     *     <li>id > 10
     *     <li>id in (1,2,3) 或 age between 10 and 18 或 name like '张%' 或 XXX is true 或 hobby is null
     *     <li>id not in (1,2,3) 或 age not between 10 and 18 或 name not like '张%' 或 hobby is not null
     * </ol>
     * <p>该方法提供解析条件关系表达式的模板：
     * <ol>
     *     <li>尝试去解析表达式的起始节点，起始节点可以是{@code not}或{@code ()}或属性。
     *     <li>如果起始节点是{@code not}或{@code ()}，则直接返回其结果。
     *     <li>如果起始节点为属性，则{@code push(attribute)}，然后去解析条件关系操作符，解析后的值是已经组装好的节点。
     * </ol>
     */
    private AbstractScopeNode eatConditionRelationalExpression() {
        if (maybeEatNotExpression()) {
            return pop();
        }
        else if (maybeEatParenExpression()) {
            return pop();
        }
        else {
            AbstractScopeNode primaryExpression = eatPrimaryExpression();
            push(primaryExpression);
            return eatConditionOperatorExpression();
        }
    }

    /**
     * 解析一个条件关系符表达式
     *
     * @return 返回一个已经解析好的条件关系符节点
     */
    private AbstractScopeNode eatConditionOperatorExpression() {
        //处理：not in, not like, not between, is not null
        if (maybeEatNotExpression()) {
            return pop();
        }
        return eatConditionOperatorNode();
    }

    /**
     * 解析一个具体的条件操作符节点
     *
     * @return 返回一个已经解析好的条件关系符节点
     */
    private AbstractScopeNode eatConditionOperatorNode() {
        AbstractScopeNode primary = pop();
        if (primary instanceof PropertyReference || primary instanceof CompoundExpression) {
            Token t = takeToken();
            TokenKind tk = t.kind;

            AbstractScopeNode value = eatScopeAttributeValue(tk);
            if (tk.isNumericConditionOperator()) {
                if (tk == TokenKind.GE) {
                    return new GE(this.expressionString, t.startPos, t.endPos, primary, value);
                }
                if (tk == TokenKind.GT) {
                    return new GT(this.expressionString, t.startPos, t.endPos, primary, value);
                }
                if (tk == TokenKind.LE) {
                    return new LE(this.expressionString, t.startPos, t.endPos, primary, value);
                }
                if (tk == TokenKind.LT) {
                    return new LT(this.expressionString, t.startPos, t.endPos, primary, value);
                }
                if (tk == TokenKind.EQ) {
                    return new EQ(this.expressionString, t.startPos, t.endPos, primary, value);
                }
                if (tk == TokenKind.NE) {
                    return new NE(this.expressionString, t.startPos, t.endPos, primary, value);
                }
            }
            if (tk == TokenKind.IN) {
                return new In(this.expressionString, t.startPos, t.endPos, primary, value);
            }
            if (tk == TokenKind.LIKE) {
                return new Like(this.expressionString, t.startPos, t.endPos, primary, value);
            }
            if (tk == TokenKind.BETWEEN) {
                return new Between(this.expressionString, t.startPos, t.endPos, primary, value);
            }
            if (tk == TokenKind.IS) {
                return new Is(this.expressionString, t.startPos, t.endPos, primary, value);
            }

        }
        throw parseException(this.tokenStreamPointer, ScopeMessage.POPPED_UNEXPECTED_NODE, PropertyReference.class.getSimpleName(), primary.getClass().getSimpleName());
    }

    private Interval eatInterval() {
        Token low = peekToken();
        Literal lowLiteral = eatLiteral();

        Token and = takeToken();

        Token high = peekToken();
        Literal hignLiteral = eatLiteral();

        checkInterval(low.kind, and.kind, high.kind);

        return new Interval(expressionString, low.startPos, high.endPos, lowLiteral, hignLiteral);
    }

    private void checkInterval(TokenKind ltk, TokenKind atk, TokenKind htk) {
        if (atk != TokenKind.AND) {
            throw parseException(this.tokenStreamPointer, ScopeMessage.BETWEEN_UNMATCHING_AND);
        }

        if (ltk != htk) {
            throw parseException(this.tokenStreamPointer, ScopeMessage.BETWEEN_INTERVAL_VALUE_TYPE_UNMATCHED, ltk.name(), htk.name());
        }
    }

    private InlineSet eatInlineSet() {
        Token lparen = takeToken();
        if (lparen.kind != TokenKind.LPAREN) {
            throw parseException(this.tokenStreamPointer - 1, ScopeMessage.UNMATCHING_LPAREN, lparen.kind.name());
        }

        TokenKind lastKind = null;
        Set<Literal> values = new LinkedHashSet<>();
        while (!peekToken(TokenKind.RPAREN)) {
            Token t = peekToken();
            if (lastKind == t.kind) {
                throw parseException(this.tokenStreamPointer, ScopeMessage.ADJACENT_DUPLICATE_TOKEN_KIND, this.expressionString.substring(lparen.startPos, t.endPos));
            }
            if (t.isLiteral()) {
                values.add(eatLiteral());
            }
            else {
                if (t.kind != TokenKind.COMMA) {
                    throw parseException(this.tokenStreamPointer, ScopeMessage.UNSUPPORTED_SET_ELEMENT_SEPARATOR, t.stringValue(), TokenKind.COMMA);
                }
                nextToken();
                Token next = peekToken();
                if (next == null) {
                    throw parseException(this.tokenStreamPointer, ScopeMessage.UNMATCHING_RPAREN);
                }
                if (lastKind == null || next.kind == TokenKind.RPAREN) {
                    throw parseException(this.tokenStreamPointer, ScopeMessage.MISSING_SET_ELEMENT, this.expressionString);
                }
            }
            lastKind = t.kind;
        }
        Token rparen = takeToken();
        return new InlineSet(this.expressionString, lparen.startPos, rparen.endPos, values);
    }

    /**
     * 解析得到一个字面量
     *
     * @return 返回一个已解析的字面量
     */
    private Literal eatLiteral() {

        Token t = takeToken();
        TokenKind tk = t.kind;
        String value = t.stringValue();
        if (tk == TokenKind.LITERAL_INT) {
            return new IntLiteral(value, this.expressionString, t.startPos, t.endPos);
        }
        if (tk == TokenKind.LITERAL_LONG) {
            return new LongLiteral(value, this.expressionString, t.startPos, t.endPos);
        }
        if (tk == TokenKind.LITERAL_REAL_FLOAT) {
            return new FloatLiteral(value, this.expressionString, t.startPos, t.endPos);
        }
        if (tk == TokenKind.LITERAL_REAL) {
            return new RealLiteral(value, this.expressionString, t.startPos, t.endPos);
        }
        if (tk == TokenKind.LITERAL_STRING) {
            return new StringLiteral(value, this.expressionString, t.startPos, t.endPos);
        }
        if (tk == TokenKind.TRUE || tk == TokenKind.FALSE) {
            return new BooleanLiteral(value, this.expressionString, t.startPos, t.endPos);
        }
        if (tk == TokenKind.NULL) {
            return new NullLiteral(this.expressionString, t.startPos, t.endPos);
        }
        throw parseException(this.tokenStreamPointer - 1, ScopeMessage.LITERAL_PARSING_ERROR, value, tk.name());

    }

    private AbstractScopeNode eatPrimaryExpression() {
        AbstractScopeNode start = eatStartNode();
        List<AbstractScopeNode> nodes = null;
        AbstractScopeNode node = eatNode();
        while (node != null) {
            if (nodes == null) {
                nodes = new ArrayList<>();
                nodes.add(start);
            }
            nodes.add(node);
            node = eatNode();
        }
        if (nodes == null) {
            return start;
        }

        String propertyName = this.expressionString.substring(start.getStartPos(),nodes.getLast().getEndPos());
        return new CompoundExpression(getValueType(propertyName),this.expressionString, start.getStartPos(), nodes.getLast().getEndPos(),
                nodes.toArray(new AbstractScopeNode[0]));
    }

    private @Nullable AbstractScopeNode eatNode() {
        return peekToken(TokenKind.DOT) ? eatDotNode() : eatNonDotNode();
    }

    private @Nullable AbstractScopeNode eatNonDotNode() {
        if (peekToken(TokenKind.LSQUARE)) {
            if (maybeEatIndexer()) {
                return pop();
            }
        }
        return null;
    }

    private @Nullable AbstractScopeNode eatDotNode() {
        if (peekToken(TokenKind.DOT)) {
            nextToken();
            if (maybeEatProperty()) {
                return pop();
            }
        }
        return null;
    }

    /**
     * 解析一个开始节点，该节点不一定位于表达式开头，可能位于表达式中间。
     */
    private AbstractScopeNode eatStartNode() {
        if (maybeEatProperty()) {
            return pop();
        }
        throw parseException(this.tokenStreamPointer, ScopeMessage.TOKEN_PARSE_ERROR, "无法解析StartNode！");
    }

    private boolean maybeEatProperty() {
        if (peekToken(TokenKind.IDENTIFIER)) {
            Token token = takeToken();
            PropertyReference property = new PropertyReference(token.stringValue(),getValueType(token.stringValue()), this.expressionString, token.startPos, token.endPos);
            push(property);
            return true;
        }
        return false;
    }
    private Class<?> getValueType(String propertyName) {
        ResourceAttribute attribute = context.getResourceAttributes().getAttribute(propertyName);
        return attribute.valueType();
    }

    private boolean maybeEatIndexer() {
        if (peekToken(TokenKind.LSQUARE)) {
            nextToken();
            Token index = peekToken();
            if (!index.isLiteral()) {//仅支持字符串和数字
                throw parseException(this.tokenStreamPointer, ScopeMessage.TOKEN_PARSE_ERROR);
            }
            Literal indexing = eatLiteral();

            Token rSquare = takeToken();
            if (rSquare.kind != TokenKind.RSQUARE) {
                throw parseException(this.tokenStreamPointer, ScopeMessage.TOKEN_PARSE_ERROR);
            }
            Indexer indexer = new Indexer(this.expressionString, index.startPos, index.endPos, indexing);
            push(indexer);
            return true;
        }
        return false;
    }

    /**
     * 如果当前{@code Token}是括号表达式，则解析该括号表达式。
     * <p><b>注意</b>：括号本身不进入最终 AST，只用来改变运算优先级
     */
    private boolean maybeEatParenExpression() {
        if (peekToken(TokenKind.LPAREN)) {
            nextToken();
            AbstractScopeNode expr = eatExpression();
            eatToken(TokenKind.RPAREN);
            push(expr);
            return true;
        }
        return false;
    }

    /**
     * 可能会消费一个{@code not}表达式
     * <p>例如：{@code not (id > 10)}
     *
     * @return 如果消费成功，返回{@code true}
     */
    private boolean maybeEatNotExpression() {
        if (peekToken(TokenKind.NOT)) {
            Token tokenNot = takeToken();
            Token t = peekToken();
            TokenKind tk = t.kind;
            if (tk == TokenKind.LPAREN) {
                push(new Not(this.expressionString, tokenNot.startPos, tokenNot.endPos, eatConditionRelationalExpression()));
                return true;
            }
            if (tk == TokenKind.IN || tk == TokenKind.LIKE || tk == TokenKind.BETWEEN) {
                push(new Not(this.expressionString, tokenNot.startPos, tokenNot.endPos, eatConditionOperatorNode()));
                return true;
            }

            if (tk == TokenKind.NULL) {
                push(new Not(this.expressionString, tokenNot.startPos, tokenNot.endPos, eatLiteral()));
                return true;
            }
            throw parseException(this.tokenStreamPointer, ScopeMessage.UNMATCHING_OPERATOR_AFTER_NOT, this.expressionString);
        }
        return false;
    }


    private AbstractScopeNode eatScopeAttributeValue(TokenKind operatorKind) {

        if (operatorKind.isNumericConditionOperator() || operatorKind == TokenKind.LIKE) {
            return eatLiteral();
        }
        if (operatorKind == TokenKind.IN) {
            return eatInlineSet();
        }
        if (operatorKind == TokenKind.BETWEEN) {
            return eatInterval();
        }
        if (operatorKind == TokenKind.IS) {
            if (maybeEatNotExpression()) {
                return pop();
            }
            return eatLiteral();
        }
        throw parseException(this.tokenStreamPointer, ScopeMessage.UNMATCHED_OPERATOR_KIND_ARGS, operatorKind, TokenKind.getConditionOperatorNames());
    }


    private void push(AbstractScopeNode newNode) {
        this.constructedNodes.push(newNode);
    }

    private AbstractScopeNode pop() {
        return this.constructedNodes.pop();
    }

    /**
     * 消费一个期待类型的{@code Token}
     *
     * @param expectedKind 期待的{@code TokenKind}
     * @return 返回该{@code Token}
     */
    private Token eatToken(TokenKind expectedKind) {
        Token t = nextToken();
        if (t == null) {
            throw parseException(this.tokenStreamPointer - 1, ScopeMessage.NO_MORE_TOKEN);
        }
        if (t.kind != expectedKind) {
            throw parseException(this.tokenStreamPointer - 1, ScopeMessage.UNEXPECTED_TOKEN, t.kind, expectedKind);
        }
        return t;
    }


    /**
     * 预览当前token
     *
     * @throws ScopeParseException 如果已经没有{@code Token}
     */
    private Token peekToken() {
        if (this.tokenStreamPointer >= this.tokenStreamLength) {
            throw parseException(this.tokenStreamPointer, ScopeMessage.NO_MORE_TOKEN);
        }
        return this.tokenStream.get(this.tokenStreamPointer);
    }


    /**
     * 拿一个{@code Token}
     *
     * @throws IllegalStateException 如果没有{@code Token}了
     */
    private Token takeToken() {
        if (this.tokenStreamPointer >= this.tokenStreamLength) {
            throw new IllegalStateException("目前已经没有Token拿取了！");
        }
        return this.tokenStream.get(this.tokenStreamPointer++);
    }


    private @Nullable Token nextToken() {
        if (this.tokenStreamPointer >= this.tokenStreamLength) {
            return null;
        }
        return this.tokenStream.get(this.tokenStreamPointer++);
    }

    private boolean peekToken(TokenKind desiredTokenKind) {
        if (this.tokenStreamPointer >= this.tokenStreamLength) {
            return false;
        }
        Token t = this.tokenStream.get(this.tokenStreamPointer);
        return t.kind == desiredTokenKind;
    }

    private ScopeParseException parseException(int position, ScopeMessage message, Object... inserts) {
        return new ScopeParseException(this.expressionString, position, message, inserts);
    }
}
