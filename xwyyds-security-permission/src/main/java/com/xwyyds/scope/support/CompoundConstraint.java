package com.xwyyds.scope.support;

import com.xwyyds.scope.Constraint;
import com.xwyyds.scope.ScopeNode;
import com.xwyyds.scope.other.ValueDomain;
import com.xwyyds.scope.ast.EQ;
import com.xwyyds.scope.ast.GE;
import com.xwyyds.scope.ast.LE;
import com.xwyyds.scope.ast.Literal;
import com.xwyyds.utils.ScopeUtils;
import org.springframework.util.Assert;

import java.util.List;

public record CompoundConstraint<T extends Comparable<T>>(String constraintName,
                                                          Constraint<T> leftConstraint,
                                                          Constraint<T> rightConstraint) implements Constraint<T> {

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

        ScopeNode left = ((SimpleConstraint) leftConstraint).constraintNode();
        ScopeNode right = ((SimpleConstraint) rightConstraint).constraintNode();
        T lv = ScopeUtils.convert(left.getChild(1, Literal.class).getOriginalValue(), ((SimpleConstraint<T>) leftConstraint).valueType());
        T rv = ScopeUtils.convert(right.getChild(1, Literal.class).getOriginalValue(), ((SimpleConstraint<T>) rightConstraint).valueType());


        if (StandardTypeComparator.INSTANCE.canCompare(lv, rv)) {
            int compared = StandardTypeComparator.INSTANCE.compare(lv, rv);
            boolean leftInclusive = left instanceof GE || left instanceof LE || left instanceof EQ;
            boolean rightInclusive = right instanceof GE || right instanceof LE || right instanceof EQ;
            if (compared < 0) {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isBetween(lv, rv, leftInclusive, rightInclusive)));
            }
            else {
                return new RangeDomain<>(List.of(RangeDomain.ValueRange.isBetween(rv, lv, rightInclusive, leftInclusive)));
            }
        }
        throw new IllegalStateException();
    }

    /**
     * 将多个针对相同属性名的属性约束，组合成一个新的属性约束
     * <p>支持：{@code id = 1 and id = 2 and id = 3 ...}
     *
     * @param constraints 给定一组相同属性名的属性约束
     * @return 返回一个新的属性约束
     */
    public static <T extends Comparable<T>> Constraint<T> and(String constraintName, Constraint<T>... constraints) {
        Assert.notNull(constraintName, "属性约束的属性名参数不能为空！");
        if (constraints == null) {
            throw new IllegalArgumentException("属性约束不能为空！");
        }
        for (Constraint<T> constraint : constraints) {
            if (!constraintName.equals(constraint.getConstraintName())) {
                throw new IllegalArgumentException("给定的属性约束参数内部的属性名与指定的属性名不一致！");
            }
        }
        return new CompoundConstraint<>(constraintName, constraints[0], constraints[1]);
    }

}