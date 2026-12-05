package com.xwyyds;

import com.baomidou.mybatisplus.extension.plugins.handler.MultiDataPermissionHandler;
import com.xwyyds.interceptor.DataPermissionContext;
import com.xwyyds.interceptor.DataPermissionContextHolder;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.Collection;

public class MybatisPlusDataPermissionHandler implements MultiDataPermissionHandler {

    private static final Log logger = LogFactory.getLog(MybatisPlusDataPermissionHandler.class);

    @Override
    public Expression getSqlSegment(Table table, Expression where, String mappedStatementId) {

        DataPermissionContext dataPermissionContext = DataPermissionContextHolder.get();
        Collection<DataPermission> dataPermissions = dataPermissionContext.getDataPermissions();
        String sqlSegment = null;
        for (DataPermission dataPermission : dataPermissions) {
            sqlSegment = dataPermission.getScope().getScopeExpression();
        }

        try {
            Expression expression = CCJSqlParserUtil.parseCondExpression(sqlSegment);
            return new AndExpression(where, expression);
        } catch (JSQLParserException e) {
            throw new RuntimeException(e);
        }
    }
}
