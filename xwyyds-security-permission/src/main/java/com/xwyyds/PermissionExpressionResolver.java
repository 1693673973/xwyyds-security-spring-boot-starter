package com.xwyyds;

@FunctionalInterface
public interface PermissionExpressionResolver {

    String DEFAULT_EXPRESSION_SEPARATOR = ":";

    Permission resolve(String permissionExpression);

}
