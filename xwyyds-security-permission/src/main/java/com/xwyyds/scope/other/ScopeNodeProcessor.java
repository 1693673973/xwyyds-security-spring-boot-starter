package com.xwyyds.scope.other;

import com.xwyyds.scope.ScopeNode;

/**
 * 作用域节点处理器
 */
@FunctionalInterface
public interface ScopeNodeProcessor<C, R> {

    /**
     * 根据上下文处理作用域节点
     *
     * @param context   与处理器相关的上下文
     * @param scopeNode 作用域节点
     * @return 返回处理结果
     */
    R doWithScopeNode(C context, ScopeNode scopeNode);

    /**
     * 获取要返回的最终结果。默认情况下，此方法返回最后一次处理的结果。
     *
     * @param result 上一次提前退出的结果，若无则返回 {@code null}
     * @return 将返回给调用方的最终结果
     */
    default R finish(R result) {
        return result;
    }
}
