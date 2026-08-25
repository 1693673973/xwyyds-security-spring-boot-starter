package com.xwyyds;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * 一个权限动作的值对象
 * <p>执行该动作前，需要检验权限
 */
public final class Action {

    public static final Action READ = new Action("READ");

    public static final Action WRITE = new Action("WRITE");

    public static final Action ANY = new Action("*");

    private final String name;

    public Action(String name) {
        Assert.hasText(name, "Action name must not be empty");
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof Action that && this.name.equals(that.name));
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public String toString() {
        return this.name;
    }
}
