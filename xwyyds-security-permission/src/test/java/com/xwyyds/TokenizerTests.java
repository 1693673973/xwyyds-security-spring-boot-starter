package com.xwyyds;

import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.support.MappedResourceAttributes;
import com.xwyyds.scope.support.StandardScopeParserContext;
import com.xwyyds.scope.standard.Token;
import com.xwyyds.scope.standard.Tokenizer;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TokenizerTests {

    static final Map<String, ResourceAttribute> comparisonAttributeMap = Map.of("id", new ResourceAttribute("id", Integer.class), "age", new ResourceAttribute("age", Integer.class), "price", new ResourceAttribute("price", Double.class), "sex", new ResourceAttribute("sex", String.class), "status", new ResourceAttribute("status", Integer.class));
    static final String comparison1 = " id >= 100 ";
    static final String comparison2 = " age > 18 and age < 60";
    static final String comparison3 = " price = 99.99";
    static final String comparison4 = " id >= 10 and sex != '男'";
    static final String comparison5 = "status != 0";


    static final Map<String, ResourceAttribute> likeAttributeMap = Map.of("name", new ResourceAttribute("name", String.class), "title", new ResourceAttribute("title", String.class));
    static final String like1 = "name like '张%'";
    static final String like2 = "name like '%张'";
    static final String like3 = "name like '%三%'";
    static final String like4 = "title not like '%测试%'";

    static final Map<String, ResourceAttribute> betweenAttributeMap = Map.of("create_time", new ResourceAttribute("create_time", LocalDate.class), "score", new ResourceAttribute("score", Float.class), "id", new ResourceAttribute("id", Integer.class));
    static final String between1 = " create_time between '2025-01-01' and '2025-12-31'";
    static final String between2 = " score not between 0 and 100";

    static final Map<String, ResourceAttribute> inAttributeMap = Map.of("dept_id", new ResourceAttribute("dept_id", Integer.class), "status", new ResourceAttribute("status", Integer.class));
    static final String in1 = "dept_id in (1, 3, 5, 7)";
    static final String in2 = "status not in (0, -1)";

    static final Map<String, ResourceAttribute> nullCheckAttributeMap = Map.of("deleted", new ResourceAttribute("deleted", Integer.class), "manager_id", new ResourceAttribute("manager_id", Integer.class));
    static final String nullCheck1 = " deleted is null";
    static final String nullCheck2 = "manager_id is not null";

    static final Map<String, ResourceAttribute> compositeAttributeMap = new HashMap<>();

    static {
        compositeAttributeMap.put("id", new ResourceAttribute("id", Integer.class));
        compositeAttributeMap.put("age", new ResourceAttribute("age", Integer.class));
        compositeAttributeMap.put("status", new ResourceAttribute("status", Integer.class));
        compositeAttributeMap.put("dept_id", new ResourceAttribute("dept_id", Integer.class));
        compositeAttributeMap.put("name", new ResourceAttribute("name", String.class));
        compositeAttributeMap.put("create_time", new ResourceAttribute("create_time", LocalDate.class));
        compositeAttributeMap.put("price", new ResourceAttribute("price", Double.class));
        compositeAttributeMap.put("title", new ResourceAttribute("title", String.class));
        compositeAttributeMap.put("role_id", new ResourceAttribute("role_id", Integer.class));
        compositeAttributeMap.put("manager_id", new ResourceAttribute("manager_id", Integer.class));
        compositeAttributeMap.put("last_login_time", new ResourceAttribute("last_login_time", LocalDate.class));
        compositeAttributeMap.put("score", new ResourceAttribute("score", Integer.class));
        compositeAttributeMap.put("deleted", new ResourceAttribute("deleted", Integer.class));
    }

    static final String composite1 = "(age >= 18 and age <= 60) or (status = 1)";
    static final String composite2 = "not (dept_id in (1,2) or name like '%test%')";
    static final String composite3 = "(create_time between '2025-01-01' and '2025-06-30') and price > 0 and title not like '%临时%'";
    static final String composite4 = "role_id = 5 and (dept_id in (10,20,30) or manager_id is not null)";
    static final String composite5 = "last_login_time between '2026-01-01' and '2026-05-30' and status != 0";
    static final String composite6 = "name like '%李' and score >= 80 and deleted is null";

    static final String composite7 = "not(not (dept_id in (1,2) or name like '%test%'))";
    static final String composite8 = "not((create_time between '2025-01-01' and '2025-06-30') and price > 0 and title not like '%临时%')";
    static final String composite9 = "not(role_id = 5 and (dept_id in (10,20,30) or manager_id is not null))";
    static final String composite10 = "not(last_login_time between '2026-01-01' and '2026-05-30' and status != 0)";
    static final String composite11 = "not(name like '%李' and score >= 80 and deleted is null)";
    static final String composite12 = "not((age >= 18 and age <= 60) or (status = 1))";


    static final Map<String, ResourceAttribute> embedMap = new HashMap<>();

    static {
        embedMap.put("user", new ResourceAttribute("user", User.class));
        embedMap.put("role", new ResourceAttribute("role", Role.class));
        embedMap.put("id", new ResourceAttribute("id", Integer.class));
        embedMap.put("user.role.id", new ResourceAttribute("user.role.id", Integer.class));
        embedMap.put("user.roles", new ResourceAttribute("user.roles", List.class));
        embedMap.put("roles", new ResourceAttribute("roles", List.class));
        embedMap.put("user.roles[1].id", new ResourceAttribute("user.roles[1].id", Integer.class));
    }
    record User(int id,String name,List<Role> roles){

    }
    record Role(int id, String name) {}

    static final String embed1 = "user.role.id > 10";
    static final String embed2 = "user.roles[1].id > 10";

    @Test
    void comparison() {//比较表达式
        List<Token> tokens1 = createTokenizer(comparison1, comparisonAttributeMap).process();
        List<Token> tokens2 = createTokenizer(comparison2, comparisonAttributeMap).process();
        List<Token> tokens3 = createTokenizer(comparison3, comparisonAttributeMap).process();
        List<Token> tokens4 = createTokenizer(comparison4, comparisonAttributeMap).process();
        List<Token> tokens5 = createTokenizer(comparison5, comparisonAttributeMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(3);
        assertThat(tokens2).isNotEmpty().hasSize(7);
        assertThat(tokens3).isNotEmpty().hasSize(3);
        assertThat(tokens4).isNotEmpty().hasSize(7);
        assertThat(tokens5).isNotEmpty().hasSize(3);
    }

    @Test
    void like() {
        List<Token> tokens1 = createTokenizer(like1, likeAttributeMap).process();
        List<Token> tokens2 = createTokenizer(like2, likeAttributeMap).process();
        List<Token> tokens3 = createTokenizer(like3, likeAttributeMap).process();
        List<Token> tokens4 = createTokenizer(like4, likeAttributeMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(3);
        assertThat(tokens2).isNotEmpty().hasSize(3);
        assertThat(tokens3).isNotEmpty().hasSize(3);
        assertThat(tokens4).isNotEmpty().hasSize(4);
    }

    @Test
    void between() {
        List<Token> tokens1 = createTokenizer(between1, betweenAttributeMap).process();
        List<Token> tokens2 = createTokenizer(between2, betweenAttributeMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(5);
        assertThat(tokens2).isNotEmpty().hasSize(6);
    }

    @Test
    void in() {
        List<Token> tokens1 = createTokenizer(in1, inAttributeMap).process();
        List<Token> tokens2 = createTokenizer(in2, inAttributeMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(11);
        assertThat(tokens2).isNotEmpty().hasSize(8);
    }

    @Test
    void nullCheck() {
        List<Token> tokens1 = createTokenizer(nullCheck1, nullCheckAttributeMap).process();
        List<Token> tokens2 = createTokenizer(nullCheck2, nullCheckAttributeMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(3);
        assertThat(tokens2).isNotEmpty().hasSize(4);
    }

    @Test
    void composite() {
        List<Token> tokens1 = createTokenizer(composite1, compositeAttributeMap).process();
        List<Token> tokens2 = createTokenizer(composite2, compositeAttributeMap).process();
        List<Token> tokens3 = createTokenizer(composite3, compositeAttributeMap).process();
        List<Token> tokens4 = createTokenizer(composite4, compositeAttributeMap).process();
        List<Token> tokens5 = createTokenizer(composite5, compositeAttributeMap).process();
        List<Token> tokens6 = createTokenizer(composite6, compositeAttributeMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(15);
        assertThat(tokens2).isNotEmpty().hasSize(14);
        assertThat(tokens3).isNotEmpty().hasSize(16);
        assertThat(tokens4).isNotEmpty().hasSize(20);
        assertThat(tokens5).isNotEmpty().hasSize(9);
        assertThat(tokens6).isNotEmpty().hasSize(11);
    }

    @Test
    void embed(){
        List<Token> tokens1 = createTokenizer(embed1, embedMap).process();
        List<Token> tokens2 = createTokenizer(embed2, embedMap).process();
        assertThat(tokens1).isNotEmpty().hasSize(7);
        assertThat(tokens2).isNotEmpty().hasSize(10);
    }

    Tokenizer createTokenizer(String scopeExpression, Map<String, ResourceAttribute> map) {
        StandardScopeParserContext context = new StandardScopeParserContext();
        context.setResourceAttributes(new MappedResourceAttributes(map));
        return new Tokenizer(scopeExpression, context);
    }

}
