package com.xwyyds;

import com.xwyyds.scope.*;
import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.parse.ScopeExpression;
import com.xwyyds.scope.parse.ScopeParserContext;
import com.xwyyds.scope.support.MappedResourceAttributes;
import com.xwyyds.scope.support.StandardScopeParserContext;
import com.xwyyds.scope.standard.InternalScopeExpressionParser;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InternalScopeExpressionParserTests extends TokenizerTests {

    @Test
    void comparison() {//比较表达式
        ScopeExpression expr1 = parser().parseExpression(comparison1, context(comparisonAttributeMap));
        ScopeExpression expr2 = parser().parseExpression(comparison2, context(comparisonAttributeMap));
        ScopeExpression expr3 = parser().parseExpression(comparison3, context(comparisonAttributeMap));
        ScopeExpression expr4 = parser().parseExpression(comparison4, context(comparisonAttributeMap));
        ScopeExpression expr5 = parser().parseExpression(comparison5, context(comparisonAttributeMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
        assertThat(expr3).isNotNull();
        assertThat(expr4).isNotNull();
        assertThat(expr5).isNotNull();
    }

    @Test
    void like() {
        ScopeExpression expr1 = parser().parseExpression(like1, context(likeAttributeMap));
        ScopeExpression expr2 = parser().parseExpression(like2, context(likeAttributeMap));
        ScopeExpression expr3 = parser().parseExpression(like3, context(likeAttributeMap));
        ScopeExpression expr4 = parser().parseExpression(like4, context(likeAttributeMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
        assertThat(expr3).isNotNull();
        assertThat(expr4).isNotNull();
    }

    @Test
    void between() {
        ScopeExpression expr1 = parser().parseExpression(between1, context(betweenAttributeMap));
        ScopeExpression expr2 = parser().parseExpression(between2, context(betweenAttributeMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
    }

    @Test
    void in() {
        ScopeExpression expr1 = parser().parseExpression(in1, context(inAttributeMap));
        ScopeExpression expr2 = parser().parseExpression(in2, context(inAttributeMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
    }

    @Test
    void nullCheck() {
        ScopeExpression expr1 = parser().parseExpression(nullCheck1, context(nullCheckAttributeMap));
        ScopeExpression expr2 = parser().parseExpression(nullCheck2, context(nullCheckAttributeMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
    }

    @Test
    void composite() {
        ScopeExpression expr1 = parser().parseExpression(composite1, context(compositeAttributeMap));
        ScopeExpression expr2 = parser().parseExpression(composite2, context(compositeAttributeMap));
        ScopeExpression expr3 = parser().parseExpression(composite3, context(compositeAttributeMap));
        ScopeExpression expr4 = parser().parseExpression(composite4, context(compositeAttributeMap));
        ScopeExpression expr5 = parser().parseExpression(composite5, context(compositeAttributeMap));
        ScopeExpression expr6 = parser().parseExpression(composite6, context(compositeAttributeMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
        assertThat(expr3).isNotNull();
        assertThat(expr4).isNotNull();
        assertThat(expr5).isNotNull();
        assertThat(expr6).isNotNull();
    }

    @Test
    void embed(){
        ScopeExpression expr1 = parser().parseExpression(embed1, context(embedMap));
        ScopeExpression expr2 = parser().parseExpression(embed2, context(embedMap));
        assertThat(expr1).isNotNull();
        assertThat(expr2).isNotNull();
    }

    InternalScopeExpressionParser parser() {
        return new InternalScopeExpressionParser();
    }

    ScopeParserContext context(Map<String, ResourceAttribute> map) {
        StandardScopeParserContext context = new StandardScopeParserContext();
        context.setResourceAttributes(new MappedResourceAttributes(map));
        return context;
    }


}
