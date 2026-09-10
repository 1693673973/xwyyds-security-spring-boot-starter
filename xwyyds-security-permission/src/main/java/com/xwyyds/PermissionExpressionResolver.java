package com.xwyyds;

@FunctionalInterface
public interface PermissionExpressionResolver {

    String DEFAULT_EXPRESSION_SEPARATOR = ":";

    String DEFAULT_ACTIONS_SEPARATOR = ",";

    Permission resolve(String permissionExpression);

}
