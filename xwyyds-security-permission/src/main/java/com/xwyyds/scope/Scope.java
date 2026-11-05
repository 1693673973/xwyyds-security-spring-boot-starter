package com.xwyyds.scope;

import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;

/**
 * 描述一个作用域，它是作用域项的集合
 */
public class Scope {

    private final List<ScopeItem> scopeItems;

    public Scope(List<ScopeItem> scopeItems) {
        this.scopeItems = scopeItems;
    }

    public boolean includes(Scope required) {
        Assert.notNull(required, "参数：目标作用域，不能为空！");
        for (ScopeItem scopeItem : required.scopeItems) {
            if (!contains(scopeItem)) {
                return false;
            }
        }
        return true;
    }

    public boolean matches(Object target){

        return false;
    }

    /**
     * 返回所有作用域项
     *
     * @return 返回的是一个不可修改的作用域项列表
     */
    public List<ScopeItem> getScopeItems() {
        return Collections.unmodifiableList(scopeItems);
    }

    private boolean contains(ScopeItem target) {
        for (ScopeItem current : this.scopeItems) {
            if (current.constraintsCount() < target.constraintsCount()) {
                continue;
            }
            if (!current.containsAll(target.constraintNames())) {
                continue;
            }
            if (current.isContainsRelationship(target)) {
                return true;
            }
        }
        return false;
    }

    public String getScopeExpression(){
        return "";
    }
}
