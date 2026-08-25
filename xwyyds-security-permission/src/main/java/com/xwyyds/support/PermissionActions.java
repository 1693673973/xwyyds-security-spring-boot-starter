package com.xwyyds.support;

import com.xwyyds.Action;
import com.xwyyds.Actions;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class PermissionActions implements Actions {

    public static final Actions NONE = new PermissionActions(Set.of());
    public static final Actions ALL = new PermissionActions(Set.of(Action.ANY));

    private final Set<Action> actions;

    private PermissionActions(Set<Action> actions) {
        Assert.notNull(actions, "actions must not be null");
        this.actions = actions;
    }

    public boolean isEmpty() {
        return this == NONE || this.actions.isEmpty();
    }

    @Override
    public boolean contains(Action action) {
        Assert.notNull(action, "action must not be null");
        return this == ALL || this.actions.contains(action);
    }

    @Override
    public boolean contains(String actionName) {
        Assert.notNull(actionName, "actionName must not be null");
        return this == ALL || this.actions.contains(new Action(actionName));
    }

    @Override
    public boolean containsAll(Actions actions) {
        Assert.notNull(actions, "actions must not be null");
        if (this == ALL) {
            return true;
        }

        if (this.actions.size() < actions.size()) {
            return false;
        }

        for (Action action : actions.getAll()) {
            if (!this.actions.contains(action)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean containsAll(String[] actionNames) {
        Assert.notNull(actionNames, "actionNames must not be null");
        if (this == ALL) {
            return true;
        }

        if (this.actions.size() < actionNames.length) {
            return false;
        }

        for (String actionName : actionNames) {
            if (actionName == null || !this.actions.contains(new Action(actionName))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Set<Action> getAll() {
        return Collections.unmodifiableSet(this.actions);
    }

    @Override
    public int size() {
        return this == ALL ? Integer.MAX_VALUE : this.actions.size();
    }


    /**
     * 工厂方法，根据给定的动作名来构建权限动作集合
     *
     * @param actionNames 一个或多个权限动作名
     * @return 不重复的权限动作集合
     */
    public static Actions of(@Nullable String[] actionNames) {
        if (actionNames == null || actionNames.length == 0) {
            return NONE;
        }
        Set<Action> result = new LinkedHashSet<>(actionNames.length);
        Action action = null;
        for (String name : actionNames) {
            if (name != null) {
                action = new Action(name);
                if (action.equals(Action.ANY)) {
                    return ALL;
                }
                result.add(new Action(name));
            }
        }
        return result.isEmpty() ? NONE : new PermissionActions(result);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof Actions that && this.actions.equals(that.getAll()));
    }

    @Override
    public int hashCode() {
        return this.actions.hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "PermissionActions.NONE" : this == ALL ? "PermissionActions.ALL" : "PermissionActions" + this.actions.toString();
    }
}
