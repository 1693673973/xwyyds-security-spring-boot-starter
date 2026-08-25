package com.xwyyds;

import com.xwyyds.scope.Scope;
import com.xwyyds.scope.parse.ScopeExpression;
import com.xwyyds.scope.parse.ScopeParserContext;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.scope.support.ScopeAstTraverser;
import com.xwyyds.scope.support.ScopeExtractor;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ScopeExtractorTests extends InternalScopeExpressionParserTests {

    @Test
    void comparison() {
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(comparison1, context(comparisonAttributeMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(comparison2, context(comparisonAttributeMap)), scopeExtractor());
        Scope scope3 = ScopeAstTraverser.traverse(null, ast(comparison3, context(comparisonAttributeMap)), scopeExtractor());
        Scope scope4 = ScopeAstTraverser.traverse(null, ast(comparison4, context(comparisonAttributeMap)), scopeExtractor());
        Scope scope5 = ScopeAstTraverser.traverse(null, ast(comparison5, context(comparisonAttributeMap)), scopeExtractor());
        assertThat(scope1.getScopeItems()).hasSize(1);
        assertThat(scope2.getScopeItems()).hasSize(1);
        assertThat(scope3.getScopeItems()).hasSize(1);
        assertThat(scope4.getScopeItems()).hasSize(1);
        assertThat(scope5.getScopeItems()).hasSize(1);
    }

    @Test
    void like() {
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(like1, context(likeAttributeMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(like2, context(likeAttributeMap)), scopeExtractor());
        Scope scope3 = ScopeAstTraverser.traverse(null, ast(like3, context(likeAttributeMap)), scopeExtractor());
        Scope scope4 = ScopeAstTraverser.traverse(null, ast(like4, context(likeAttributeMap)), scopeExtractor());
        assertThat(scope1.getScopeItems()).hasSize(1);
        assertThat(scope2.getScopeItems()).hasSize(1);
        assertThat(scope3.getScopeItems()).hasSize(1);
        assertThat(scope4.getScopeItems()).hasSize(1);
    }

    @Test
    void between() {
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(between1, context(betweenAttributeMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(between2, context(betweenAttributeMap)), scopeExtractor());
        assertThat(scope1.getScopeItems()).hasSize(1);
        assertThat(scope2.getScopeItems()).hasSize(1);
    }

    @Test
    void in() {
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(in1, context(inAttributeMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(in2, context(inAttributeMap)), scopeExtractor());
        assertThat(scope1.getScopeItems()).hasSize(1);
        assertThat(scope2.getScopeItems()).hasSize(1);
    }

    @Test
    void nullCheck() {
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(nullCheck1, context(nullCheckAttributeMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(nullCheck2, context(nullCheckAttributeMap)), scopeExtractor());
        assertThat(scope1.getScopeItems()).hasSize(1);
        assertThat(scope2.getScopeItems()).hasSize(1);
    }

    @Test
    void composite() {
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(composite1, context(compositeAttributeMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(composite2, context(compositeAttributeMap)), scopeExtractor());
        Scope scope3 = ScopeAstTraverser.traverse(null, ast(composite3, context(compositeAttributeMap)), scopeExtractor());
        Scope scope4 = ScopeAstTraverser.traverse(null, ast(composite4, context(compositeAttributeMap)), scopeExtractor());
        Scope scope5 = ScopeAstTraverser.traverse(null, ast(composite5, context(compositeAttributeMap)), scopeExtractor());
        Scope scope6 = ScopeAstTraverser.traverse(null, ast(composite6, context(compositeAttributeMap)), scopeExtractor());

        Scope scope7 = ScopeAstTraverser.traverse(null, ast(composite7, context(compositeAttributeMap)), scopeExtractor());
        Scope scope8 = ScopeAstTraverser.traverse(null, ast(composite8, context(compositeAttributeMap)), scopeExtractor());
        Scope scope9 = ScopeAstTraverser.traverse(null, ast(composite9, context(compositeAttributeMap)), scopeExtractor());
        Scope scope10 = ScopeAstTraverser.traverse(null, ast(composite10, context(compositeAttributeMap)), scopeExtractor());
        Scope scope11 = ScopeAstTraverser.traverse(null, ast(composite11, context(compositeAttributeMap)), scopeExtractor());
        Scope scope12 = ScopeAstTraverser.traverse(null, ast(composite12, context(compositeAttributeMap)), scopeExtractor());


        assertThat(scope1.getScopeItems()).hasSize(2);
        assertThat(scope2.getScopeItems()).hasSize(1);
        assertThat(scope3.getScopeItems()).hasSize(1);
        assertThat(scope4.getScopeItems()).hasSize(2);
        assertThat(scope5.getScopeItems()).hasSize(1);
        assertThat(scope6.getScopeItems()).hasSize(1);
    }

    @Test
    void embed(){
        Scope scope1 = ScopeAstTraverser.traverse(null, ast(embed1, context(embedMap)), scopeExtractor());
        Scope scope2 = ScopeAstTraverser.traverse(null, ast(embed2, context(embedMap)), scopeExtractor());

        assertThat(scope1.getScopeItems()).hasSize(1);
        assertThat(scope2.getScopeItems()).hasSize(1);
    }
    AbstractScopeNode ast(String scopeExpressionString, @Nullable ScopeParserContext context) {
        ScopeExpression scope = parser().parseExpression(scopeExpressionString, context);
        return scope.getAst();
    }

    ScopeExtractor scopeExtractor() {
        return new ScopeExtractor();
    }
}
