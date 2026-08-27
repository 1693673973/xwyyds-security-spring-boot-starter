package com.xwyyds;


import com.xwyyds.support.PermissionActions;

import java.util.Set;

/**
 * 描述多个权限动作
 */
public interface Actions {

    Actions ALL = PermissionActions.ALL;

    /**
     * 是否包含该权限动作
     *
     * @param action 权限动作
     * @return 如果包含该权限动作，则返回{@code true}
     */
    boolean contains(Action action);

    /**
     * 是否包含该动作名称
     *
     * @param actionName 权限动作名称
     * @return 如果包含该权限动作，则返回{@code true}
     */
    default boolean contains(String actionName) {
        return contains(new Action(actionName));
    }

    ;

    /**
     * 是否包含所有动作
     *
     * @param actions 给定一组权限动作
     * @return 如果有任意一个不包含，则返回{@code false}。
     */
    boolean containsAll(Actions actions);

    /**
     * 是否包含所有动作名称
     *
     * @param actionNames 给定一组权限动作名
     * @return 如果有任意一个不包含，则返回{@code false}。
     */
    boolean containsAll(String[] actionNames);

    /**
     * 获取所有权限动作
     *
     * @return 权限动作集合
     */
    Set<Action> getAll();

    /**
     * 当前动作的数量
     *
     * @return 权限动作数量
     */
    int size();
}
