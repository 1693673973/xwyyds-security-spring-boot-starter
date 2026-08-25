package com.xwyyds;

import com.xwyyds.scope.Scope;
import com.xwyyds.scope.support.ScopeAstTraverser;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ScopeTests extends ScopeExtractorTests {
    String time0 = "create_time = '2026-01-02'";

    String time1 = "create_time between '2026-01-01' and '2026-02-02'";
    String time2 = "create_time between '2026-01-02' and '2026-02-01'";

    String time3 = "create_time > '2026-01-01'";
    String time4 = "create_time >= '2026-01-01'";
    String time5 = "create_time < '2026-01-01'";
    String time6 = "create_time <= '2026-01-01'";

    String time7 = "create_time > '2026-01-01' and create_time < '2026-02-01'";
    String time8 = "create_time >= '2026-01-01' and create_time <= '2026-02-01'";
    String time9 = "create_time >= '2026-01-01' and create_time < '2026-02-01'";
    String time10 = "create_time > '2026-01-01' and create_time <= '2026-02-01'";


    String comparison0 = "id > 1";
    String comparison1 = "id >= 1";
    String comparison2 = "id > 1 and id < 2";
    String comparison3 = "id > 1 and id <= 2";
    String comparison4 = "id >= 1 and id <= 2";

    String in0 = "id in(1,2,3)";
    String in1 = "id in(1,2)";
    String in2 = "price in(3.14,3.15)";
    String in3 = "price in(3.14)";
    String in4 = "create_time in('2026-01-01','2026-02-01')";
    String in5 = "create_time in('2026-01-01')";
    String in6 = "create_time not in('2026-01-01')";


    String like0 = "name like 'XXX'";
    String like1 = "name like '%XXX'";
    String like2 = "name like 'XXX%'";
    String like3 = "name like '%XXX%'";
    String like4 = "name like '1XXX'";
    String like5 = "name like 'XXX1'";
    String like6 = "name like '1XXX1'";
    String like7 = "name like '%X'";
    String like8 = "name like 'X%'";
    String like9 = "name like 'aaXXXbb'";
    String like10 = "name not like 'aaXXXbb'";


    @Test
    public void comparison() {
        Scope scope0 = getScope(comparison0);
        Scope scope1 = getScope(comparison1);
        Scope scope2 = getScope(comparison2);
        Scope scope3 = getScope(comparison3);
        Scope scope4 = getScope(comparison4);
        assertThat(scope1.includes(scope0)).isTrue();
        assertThat(scope0.includes(scope1)).isFalse();

        assertThat(scope0.includes(scope2)).isTrue();
        assertThat(scope2.includes(scope0)).isFalse();

        assertThat(scope3.includes(scope2)).isTrue();
        assertThat(scope2.includes(scope3)).isFalse();

        assertThat(scope4.includes(scope0)).isFalse();
        assertThat(scope4.includes(scope1)).isFalse();
        assertThat(scope4.includes(scope2)).isTrue();
        assertThat(scope4.includes(scope3)).isTrue();

    }

    @Test
    public void time() {
        Scope scope0 = getScope(time0);
        Scope scope1 = getScope(time1);
        Scope scope2 = getScope(time2);
        Scope scope3 = getScope(time3);
        Scope scope4 = getScope(time4);
        Scope scope5 = getScope(time5);
        Scope scope6 = getScope(time6);
        Scope scope7 = getScope(time7);
        Scope scope8 = getScope(time8);
        Scope scope9 = getScope(time9);
        Scope scope10 = getScope(time10);


        assertThat(scope1.includes(scope0)).isTrue();
        assertThat(scope2.includes(scope0)).isTrue();
        assertThat(scope1.includes(scope2)).isTrue();
        assertThat(scope2.includes(scope1)).isFalse();

        assertThat(scope3.includes(scope1)).isFalse();
        assertThat(scope3.includes(scope2)).isTrue();
        assertThat(scope4.includes(scope3)).isTrue();
        assertThat(scope4.includes(scope5)).isFalse();
        assertThat(scope5.includes(scope6)).isFalse();
        assertThat(scope6.includes(scope5)).isTrue();

        assertThat(scope7.includes(scope1)).isFalse();
        assertThat(scope1.includes(scope7)).isTrue();
        assertThat(scope8.includes(scope7)).isTrue();
        assertThat(scope8.includes(scope9)).isTrue();
        assertThat(scope10.includes(scope7)).isTrue();
    }


    @Test
    void in() {
        Scope scope0 = getScope(in0);
        Scope scope1 = getScope(in1);
        Scope scope2 = getScope(in2);
        Scope scope3 = getScope(in3);
        Scope scope4 = getScope(in4);
        Scope scope5 = getScope(in5);
        Scope scope6 = getScope(in6);

        assertThat(scope1.includes(scope0)).isFalse();
        assertThat(scope0.includes(scope1)).isTrue();

        assertThat(scope2.includes(scope3)).isTrue();
        assertThat(scope3.includes(scope2)).isFalse();

        assertThat(scope4.includes(scope5)).isTrue();
        assertThat(scope5.includes(scope4)).isFalse();

        assertThat(scope4.includes(scope6)).isFalse();
        assertThat(scope6.includes(scope4)).isFalse();

    }


    @Test
    void like() {
        Scope scope0 = getScope(like0);
        Scope scope1 = getScope(like1);
        Scope scope2 = getScope(like2);
        Scope scope3 = getScope(like3);
        Scope scope4 = getScope(like4);
        Scope scope5 = getScope(like5);
        Scope scope6 = getScope(like6);
        Scope scope7 = getScope(like7);
        Scope scope8 = getScope(like8);
        Scope scope9 = getScope(like9);
        Scope scope10 = getScope(like10);

        assertThat(scope1.includes(scope1)).isTrue();
        assertThat(scope1.includes(scope0)).isTrue();
        assertThat(scope2.includes(scope0)).isTrue();
        assertThat(scope3.includes(scope0)).isTrue();
        assertThat(scope3.includes(scope1)).isTrue();
        assertThat(scope3.includes(scope2)).isTrue();
        assertThat(scope3.includes(scope3)).isTrue();
        assertThat(scope1.includes(scope4)).isTrue();
        assertThat(scope2.includes(scope4)).isFalse();
        assertThat(scope2.includes(scope5)).isTrue();
        assertThat(scope3.includes(scope6)).isTrue();
        assertThat(scope1.includes(scope6)).isFalse();
        assertThat(scope7.includes(scope0)).isTrue();
        assertThat(scope8.includes(scope0)).isTrue();
        assertThat(scope3.includes(scope9)).isTrue();
        assertThat(scope8.includes(scope9)).isFalse();


        //包含、相交、不相交
        assertThat(scope3.includes(scope10)).isFalse();
        assertThat(scope10.includes(scope3)).isFalse();
        assertThat(scope10.includes(scope0)).isTrue();
        assertThat(scope10.includes(scope1)).isTrue();
        assertThat(scope10.includes(scope2)).isTrue();
        assertThat(scope10.includes(scope4)).isTrue();
        assertThat(scope10.includes(scope5)).isTrue();
        assertThat(scope10.includes(scope6)).isTrue();
        assertThat(scope10.includes(scope7)).isTrue();
        assertThat(scope10.includes(scope8)).isTrue();
        assertThat(scope10.includes(scope9)).isFalse();


    }

    private Scope getScope(String expression) {
        return ScopeAstTraverser.traverse(null, ast(expression, context(compositeAttributeMap)), scopeExtractor());
    }

}
