package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ValueDomain;

import java.util.ArrayList;
import java.util.List;

/**
 * 描述一个范围域
 * <p>允许组合多个值范围：{@code (2,3) and (4,15]}
 */
public record RangeDomain<T extends Comparable<T>>(List<ValueRange<T>> valueRanges) implements ValueDomain<T> {

    @Override
    public boolean isIncluded(ValueDomain<T> target) {

        if (target instanceof RangeDomain<T>(List<ValueRange<T>> ranges)) {
            for (ValueRange<T> tr : ranges) {
                boolean included = false;
                for (ValueRange<T> cr : this.valueRanges) {
                    if (cr.isIncluded(tr)) {
                        included = true;
                        break;
                    }
                }
                if (!included) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public ValueDomain<T> and(ValueDomain<T> target) {
        if (target instanceof RangeDomain<T> trd) {


            int cs = this.valueRanges.size();
            int ts = trd.valueRanges.size();
            List<ValueRange<T>> result = new ArrayList<>(cs + ts);
            result.addAll(this.valueRanges);
            result.addAll(trd.valueRanges);
            return new RangeDomain<T>(result);
        }

        throw new IllegalStateException();
    }



    public record ValueRange<T extends Comparable<T>>(Bound<T> lower, Bound<T> upper) {

        public boolean isIncluded(ValueRange<T> target) {
            //(A , B) (A , B] [A , B) [A , B]
            return compareLower(target) && compareUpper(target);
        }

        private boolean compareLower(ValueRange<T> target) {
            Bound<T> currentLower = this.lower;
            Bound<T> targetLower = target.lower;
            if (currentLower.kind == BoundKind.NEGATIVE_INFINITY) {
                return true;
            }
            else if (targetLower.kind == BoundKind.NEGATIVE_INFINITY) {
                return false;
            }
            T currentValue = currentLower.value;
            T targetValue = targetLower.value;
            boolean targetLowerInclusive = targetLower.inclusive;

            int t = currentValue.compareTo(targetValue);
            if (t > 0) {//当前(1,10) 目标(0,10)，提前失败
                return false;
            }
            else return t != 0 || currentLower.inclusive || !targetLowerInclusive;//当前(0,10) 目标[0,10)，提前失败
        }

        private boolean compareUpper(ValueRange<T> target) {
            if (this.upper.kind == BoundKind.POSITIVE_INFINITY) {
                return true;
            }
            else if (target.upper.kind == BoundKind.POSITIVE_INFINITY) {
                return false;
            }

            T targetValue = target.upper.value;
            boolean targetUpperInclusive = target.upper.inclusive;

            int t = this.upper.value.compareTo(targetValue);
            if (t < 0) {//当前(0,9) 目标(0,10)，提前失败
                return false;
            }
            else return t != 0 || this.upper.inclusive || !targetUpperInclusive;//当前(0,10) 目标(0,10]，提前失败
        }

        public static <T extends Comparable<T>> ValueRange<T> isGE(T value) {
            return new ValueRange<>(Bound.close(value), Bound.positiveInfinity());
        }

        public static <T extends Comparable<T>> ValueRange<T> isGT(T value) {
            return new ValueRange<>(Bound.open(value), Bound.positiveInfinity());
        }

        public static <T extends Comparable<T>> ValueRange<T> isLE(T value) {
            return new ValueRange<>(Bound.negativeInfinity(), Bound.close(value));
        }

        public static <T extends Comparable<T>> ValueRange<T> isLT(T value) {
            return new ValueRange<>(Bound.negativeInfinity(), Bound.open(value));
        }

        public static <T extends Comparable<T>> ValueRange<T> isEQ(T value) {
            return new ValueRange<>(Bound.close(value), Bound.close(value));
        }

        public static <T extends Comparable<T>> ValueRange<T> isBetween(T lower, T upper) {
            return new ValueRange<>(Bound.open(lower), Bound.open(upper));
        }

        public static <T extends Comparable<T>> ValueRange<T> isBetweenWithInclusive(T lower, T upper) {
            return new ValueRange<>(Bound.close(lower), Bound.close(upper));
        }

        public static <T extends Comparable<T>> ValueRange<T> isBetween(T lower, T upper, boolean lowerInclusive, boolean upperInclusive) {
            return new ValueRange<>(lowerInclusive ? Bound.close(lower) : Bound.open(lower), upperInclusive ? Bound.close(upper) : Bound.open(upper));
        }

    }

    private record Bound<T extends Comparable<T>>(BoundKind kind, T value, boolean inclusive) {

        public static final Bound<?> POSITIVE_INFINITY_BOUND = new Bound<>(BoundKind.POSITIVE_INFINITY, null, false);
        public static final Bound<?> NEGATIVE_INFINITY_BOUND = new Bound<>(BoundKind.NEGATIVE_INFINITY, null, false);

        private Bound {
            if (kind == BoundKind.FINITE && value == null) {
                throw new IllegalArgumentException("有界边界必须有值！");
            }
        }

        public static <T extends Comparable<T>> Bound<T> close(T value) {
            return new Bound<>(BoundKind.FINITE, value, true);
        }

        public static <T extends Comparable<T>> Bound<T> open(T value) {
            return new Bound<>(BoundKind.FINITE, value, false);
        }

        @SuppressWarnings("unchecked")
        public static <T extends Comparable<T>> Bound<T> positiveInfinity() {
            return (Bound<T>) POSITIVE_INFINITY_BOUND;
        }

        @SuppressWarnings("unchecked")
        public static <T extends Comparable<T>> Bound<T> negativeInfinity() {
            return (Bound<T>) NEGATIVE_INFINITY_BOUND;
        }

    }

    private enum BoundKind {
        NEGATIVE_INFINITY,//负无穷边界
        FINITE,//有界边界
        POSITIVE_INFINITY,//正无穷边界
    }

}
