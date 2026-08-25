package com.xwyyds.scope;

import com.xwyyds.scope.support.CompoundConstraint;
import org.jspecify.annotations.Nullable;

import java.util.*;


public record ScopeItem(
        Map<String, Constraint<?>> constraintsMapping) {

    public static final ScopeItem EMPTY = new ScopeItem(Map.of());

    public ScopeItem(Map<String, Constraint<?>> constraintsMapping) {
        this.constraintsMapping = Collections.unmodifiableMap(constraintsMapping);
    }

    public boolean contains(String attributeName) {
        return this.constraintsMapping.containsKey(attributeName);
    }

    public boolean containsAll(Set<String> attributeNames) {
        return this.constraintsMapping.keySet().containsAll(attributeNames);
    }

    public int constraintsCount() {
        return this.constraintsMapping.size();
    }

    public Set<String> constraintNames() {
        return this.constraintsMapping.keySet();
    }

    public @Nullable Constraint<?> getConstraint(String attributeName) {
        return this.constraintsMapping.get(attributeName);
    }

    public boolean isContainsRelationship(ScopeItem target) {
        for (Map.Entry<String, Constraint<?>> entry : target.constraintsMapping.entrySet()) {
            String attributeName = entry.getKey();

            Constraint<?> constraint = this.constraintsMapping.get(attributeName);
            Constraint<?> current = entry.getValue();

            if (!constraint.includes(current)) {
                return false;
            }
        }
        return true;
    }

    public static ScopeItem and(ScopeItem... scopeItems) {
        if (scopeItems == null) {
            return EMPTY;
        }
        Map<String, Constraint<?>> map = new HashMap<>();
        for (ScopeItem item : scopeItems) {
            for (Map.Entry<String, Constraint<?>> entry : item.constraintsMapping.entrySet()) {
                String attributeName = entry.getKey();
                Constraint<?> value = entry.getValue();
                if (map.containsKey(attributeName)) {
                    map.put(attributeName, connectConstraint(attributeName, map.get(attributeName), value));
                }
                else {
                    map.put(attributeName, value);
                }
            }
        }
        return new ScopeItem(map);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> Constraint<T> connectConstraint(String attributeName, Constraint<?> existed, Constraint<?> constraint) {
        return CompoundConstraint.and(attributeName, (Constraint<T>) existed, (Constraint<T>) constraint);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (other instanceof ScopeItem(Map<String, Constraint<?>> mapping)) {
            if (this.constraintsMapping.size() != mapping.size()) {
                return false;
            }
            return this.constraintsMapping.equals(mapping);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this == EMPTY ? Objects.hashCode(EMPTY) : this.constraintsMapping.hashCode();
    }

    @Override
    public String toString() {
        return this.constraintsMapping.values().toString();
    }
}