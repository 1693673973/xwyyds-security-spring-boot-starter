package com.xwyyds;

import com.xwyyds.context.SecurityContext;

/**
 * 描述一个安全条件
 */
@FunctionalInterface
public interface SecurityCondition<C extends SecurityContext> {

    SecurityCondition<?> TRUE = context -> true;
    SecurityCondition<?> FALSE = context -> false;

    /**
     * 根据上下文判断条件是否匹配
     *
     * @param context 安全上下文
     * @return 条件是否匹配
     */
    boolean matches(C context);
}
