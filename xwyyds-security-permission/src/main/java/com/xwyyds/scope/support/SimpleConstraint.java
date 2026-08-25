package com.xwyyds.scope.support;

import com.xwyyds.scope.ast.*;
import com.xwyyds.scope.Constraint;
import com.xwyyds.scope.ScopeNode;
import com.xwyyds.scope.other.ValueDomain;
import com.xwyyds.utils.ScopeUtils;

import java.util.List;
import java.util.stream.Collectors;

public record SimpleConstraint<T extends Comparable<T>>(String constraintName, Class<?> valueType,
                                                        ScopeNode constraintNode) implements Constraint<T> {
    @Override
    public boolean includes(Constraint<?> target) {
        ValueDomain<T> current = this.getValueDomain();
        ValueDomain<T> targetValueDomain = (ValueDomain<T>) target.getValueDomain();
        return current.isIncluded(targetValueDomain);
    }

    @Override
    public String getConstraintName() {
        return this.constraintName;
    }

    @Override
    public ValueDomain<T> getValueDomain() {
        if (this.constraintNode instanceof ConditionOperator conditionOperator) {
            return getValueDomain(conditionOperator, conditionOperator instanceof Not);
        }
        throw new IllegalArgumentException();
    }

    private ValueDomain<T> getValueDomain(ConditionOperator conditionOperator, boolean negated) {
        if (conditionOperator.isBasicComparisonOperator()) {
            T value = (T) ScopeUtils.getValueFromLiteral(conditionOperator.getChild(1, Literal.class),valueType);
            if (conditionOperator instanceof GE) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isGE(value)));
            }
            else if (conditionOperator instanceof GT) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isGT(value)));
            }
            else if (conditionOperator instanceof LE) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isLE(value)));
            }
            else if (conditionOperator instanceof LT) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isLT(value)));
            }
            else if (conditionOperator instanceof EQ) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isEQ(value)));
            }
            else if (conditionOperator instanceof NE) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isLT(value), RangeDomain.ValueRange.isGT(value)));
            }
        }
        else if (conditionOperator instanceof In node) {
            return getValueDomain(node.getChild(1, InlineSet.class), negated);
        }
        else if (conditionOperator instanceof Like node) {
            return getValueDomain(node.getChild(1, StringLiteral.class), negated);
        }
        else if (conditionOperator instanceof Between node) {
            return getValueDomainFromInterval(node.getChild(1, Interval.class), negated);
        }
        else if (conditionOperator instanceof Is node) {
            return getValueDomainForIs(node.getChild(1));
        }
        else if (conditionOperator instanceof Not node) {
            return getValueDomain(node.getChild(0, ConditionOperator.class), true);
        }
        throw new IllegalArgumentException();
    }

    private ValueDomain<T> getValueDomain(InlineSet set, boolean negated) {
        return new DiscreteDomain<>(set.getValues().stream()
                .map(literal -> (T) ScopeUtils.getValueFromLiteral(literal,valueType))
                .collect(Collectors.toSet()), negated);
    }

    private ValueDomain<T> getValueDomain(Literal likeLiteral, boolean negated) {
        String originalValue = likeLiteral.getOriginalValue();
        return new PatternDomain<>(originalValue, negated, PatternDomain.DEFAULT_ESCAPE_CHAR);
    }

    private ValueDomain<T> getValueDomainForIs(ScopeNode valueNode) {
        if (valueNode instanceof Not node) {
            return new SingleDomain<>((T) ScopeUtils.getValueFromLiteral(node.getChild(0, NullLiteral.class),valueType), true);
        }
        else if (valueNode instanceof Literal node) {
            return new SingleDomain<>((T) ScopeUtils.getValueFromLiteral(node,valueType), false);
        }
        throw new IllegalArgumentException();
    }

    private ValueDomain<T> getValueDomainFromInterval(Interval interval, boolean negated) {
        T lower = (T) ScopeUtils.getValueFromLiteral(interval.getLower(),valueType);
        T upper = (T) ScopeUtils.getValueFromLiteral(interval.getUpper(),valueType);


        if (negated) {
            return new RangeDomain<>(List.of(RangeDomain.ValueRange.isLT(lower), RangeDomain.ValueRange.isGT(upper)));
        }
        else {
            return new RangeDomain<>(List.of(RangeDomain.ValueRange.isBetweenWithInclusive(lower, upper)));
        }
    }
}
