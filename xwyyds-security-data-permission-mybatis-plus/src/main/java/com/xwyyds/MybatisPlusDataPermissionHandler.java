package com.xwyyds;

import com.baomidou.mybatisplus.extension.plugins.handler.MultiDataPermissionHandler;
import com.xwyyds.interceptor1.DataPermissionControlContext;
import com.xwyyds.scope.Scope;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class MybatisPlusDataPermissionHandler implements MultiDataPermissionHandler {

    private static final Log logger = LogFactory.getLog(MybatisPlusDataPermissionHandler.class);

    private DataPermissionControlContext context;

    public void setContext(DataPermissionControlContext context) {
        this.context = context;
    }

    @Override
    public Expression getSqlSegment(Table table, Expression where, String mappedStatementId) {

        Scope scope = context.getScope();
        String sqlSegment = scope.getScopeExpression();
        try {
            Expression expression = CCJSqlParserUtil.parseCondExpression(sqlSegment);
            return new AndExpression(where, expression);
        } catch (JSQLParserException e) {
            throw new RuntimeException(e);
        }
    }
}
