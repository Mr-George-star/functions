package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public final class Interval implements MathSet {
    private final Bound lowerBound;
    private final Bound upperBound;
    private final Predicate<Context> isEmpty;

    private Interval(@NotNull ArithmeticExpression lowerBound,
                     @NotNull ArithmeticExpression upperBound,
                     @NotNull BoundType lowerBoundType,
                     @NotNull BoundType upperBoundType) {
        if (lowerBound instanceof InfinityExpression infinity && (infinity.isPositive() || lowerBoundType != BoundType.EXCLUSIVE)) {
            throw new IllegalArgumentException("Invalid lower bound");
        }
        if (upperBound instanceof InfinityExpression infinity && (!infinity.isPositive() || upperBoundType != BoundType.EXCLUSIVE)) {
            throw new IllegalArgumentException("Invalid upper bound");
        }

        this.lowerBound = new Bound(lowerBoundType, false, lowerBound);
        this.upperBound = new Bound(upperBoundType, true, upperBound);
        this.isEmpty = context -> {
            ComparisonResult result = lowerBound.compareTo(context, upperBound);
            if (result == ComparisonResult.GREATER) {
                return true;
            }
            if (result == ComparisonResult.EQUAL) {
                return lowerBoundType == BoundType.EXCLUSIVE || upperBoundType == BoundType.EXCLUSIVE;
            }
            return false;
        };
    }

    @NotNull
    public static Interval of(@NotNull ArithmeticExpression lowerBound,
                              @NotNull ArithmeticExpression upperBound,
                              @NotNull BoundType lowerBoundType,
                              @NotNull BoundType upperBoundType) {
        return new Interval(lowerBound, upperBound, lowerBoundType, upperBoundType);
    }

    private static void validateIntervalBounds(@NotNull Context context, @NotNull Interval interval) {
        ComparisonResult result = interval.lowerBound.getBound().compareTo(context, interval.upperBound.getBound());
        if (!(result == ComparisonResult.LESS || result == ComparisonResult.EQUAL)) {
            throw new IllegalStateException("The lower bound should be lesser than the upper bound");
        }
    }

    @NotNull
    public Bound getLowerBound() {
        return this.lowerBound;
    }

    @NotNull
    public Bound getUpperBound() {
        return this.upperBound;
    }

    boolean canAggregate(@NotNull Context context, @NotNull Interval other) {
        validateIntervalBounds(context, this);
        validateIntervalBounds(context, other);
        ComparisonResult result = this.upperBound.getBound().compareTo(context, other.lowerBound.getBound());
        if (result == ComparisonResult.LESS || result == ComparisonResult.UNKNOWN || result == ComparisonResult.INCOMPARABLE) {
            return false;
        }
        if (result == ComparisonResult.EQUAL &&
                this.upperBound.getType() == BoundType.EXCLUSIVE &&
                other.lowerBound.getType() == BoundType.EXCLUSIVE) {
            return false;
        }
        ComparisonResult upperResult = this.upperBound.getBound().compareTo(context, other.upperBound.getBound());
        return upperResult == ComparisonResult.LESS ||
                upperResult == ComparisonResult.EQUAL ||
                upperResult == ComparisonResult.GREATER;
    }

    @NotNull
    Interval merge(@NotNull Context context, @NotNull Interval other) {
        validateIntervalBounds(context, this);
        validateIntervalBounds(context, other);
        Bound lower = this.lowerBound.mergeForUnion(context, other.lowerBound);
        Bound upper = this.upperBound.mergeForUnion(context, other.upperBound);
        return new Interval(lower.getBound(), upper.getBound(), lower.getType(), upper.getType());
    }

    @NotNull
    MathSet intersect(@NotNull Context context, @NotNull Interval other) {
        validateIntervalBounds(context, this);
        validateIntervalBounds(context, other);
        try {
            Bound lower = this.lowerBound.mergeForIntersection(context, other.lowerBound);
            Bound upper = this.upperBound.mergeForIntersection(context, other.upperBound);
            ComparisonResult result = lower.getBound().compareTo(context, upper.getBound());
            return switch (result) {
                case LESS -> new Interval(lower.getBound(), upper.getBound(), lower.getType(), upper.getType());
                case EQUAL -> {
                    if (lower.getType() == BoundType.EXCLUSIVE || upper.getType() == BoundType.EXCLUSIVE) {
                        yield MathSet.empty();
                    }
                    yield new Interval(lower.getBound(), upper.getBound(), lower.getType(), upper.getType());
                }
                case GREATER -> MathSet.empty();
                case UNKNOWN, INCOMPARABLE -> IntersectSet.of(this, other);
            };
        } catch (IllegalStateException exception) {
            return IntersectSet.of(this, other);
        }
    }

    @NotNull
    MathSet subtract(@NotNull Context context, @NotNull Interval other) {
        validateIntervalBounds(context, this);
        validateIntervalBounds(context, other);
        if (isEmptyInterval(context, this)) {
            return MathSet.empty();
        }
        if (isEmptyInterval(context, other)) {
            return this;
        }

        ComparisonResult lower = this.lowerBound.getBound().compareTo(context, other.lowerBound.getBound());
        return switch (lower) {
            case LESS -> {
                ComparisonResult upperToLower = this.upperBound.getBound().compareTo(context, other.lowerBound.getBound());
                yield switch (upperToLower) {
                    case LESS -> this;
                    case EQUAL -> {
                        BoundType upperType = this.upperBound.getType() == BoundType.INCLUSIVE
                                && other.lowerBound.getType() == BoundType.EXCLUSIVE
                                ? BoundType.INCLUSIVE : BoundType.EXCLUSIVE;
                        yield new Interval(this.lowerBound.getBound(), this.upperBound.getBound(),
                                this.lowerBound.getType(), upperType);
                    }
                    case GREATER -> {
                        ComparisonResult upper = this.upperBound.getBound().compareTo(context, other.upperBound.getBound());
                        Interval left = new Interval(this.lowerBound.getBound(), other.lowerBound.getBound(),
                                this.lowerBound.getType(), other.lowerBound.getType().invert());
                        yield switch (upper) {
                            case LESS -> left;
                            case EQUAL -> {
                                if (this.upperBound.getType() == BoundType.INCLUSIVE && other.upperBound.getType() == BoundType.EXCLUSIVE) {
                                    yield left.union(context,
                                            new Interval(this.upperBound.getBound(), this.upperBound.getBound(),
                                                    BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                                    );
                                }
                                yield left;
                            }
                            case GREATER -> left.union(context,
                                    new Interval(other.upperBound.getBound(), this.upperBound.getBound(),
                                            other.upperBound.getType().invert(), this.upperBound.getType())
                            );
                            case UNKNOWN, INCOMPARABLE -> new DifferenceSet(this, other);
                        };
                    }
                    case UNKNOWN, INCOMPARABLE -> new DifferenceSet(this, other);
                };
            }
            case EQUAL -> {
                ComparisonResult upper = this.upperBound.getBound().compareTo(context, other.upperBound.getBound());
                yield switch (upper) {
                    case LESS -> {
                        if (this.lowerBound.getType() == BoundType.INCLUSIVE && other.lowerBound.getType() == BoundType.EXCLUSIVE) {
                            yield ExplicitSet.of(this.lowerBound.getBound());
                        } else {
                            yield MathSet.empty();
                        }
                    }
                    case EQUAL -> {
                        Set<ArithmeticExpression> elements = new HashSet<>();
                        if (this.lowerBound.getType() == BoundType.INCLUSIVE && other.lowerBound.getType() == BoundType.EXCLUSIVE) {
                            elements.add(this.lowerBound.getBound());
                        }
                        if (this.upperBound.getType() == BoundType.INCLUSIVE && other.upperBound.getType() == BoundType.EXCLUSIVE) {
                            elements.add(this.upperBound.getBound());
                        }
                        yield elements.isEmpty() ? MathSet.empty() : ExplicitSet.of(elements);
                    }
                    case GREATER -> {
                        Interval interval = new Interval(other.upperBound.getBound(), this.upperBound.getBound(),
                                other.upperBound.getType().invert(), this.upperBound.getType());
                        if (this.lowerBound.getType() == BoundType.INCLUSIVE && other.lowerBound.getType() == BoundType.EXCLUSIVE) {
                            yield ExplicitSet.of(this.lowerBound.getBound()).union(context, interval);
                        } else {
                            yield interval;
                        }
                    }
                    case UNKNOWN, INCOMPARABLE -> new DifferenceSet(this, other);
                };
            }
            case GREATER -> {
                ComparisonResult upperToLower = this.lowerBound.getBound().compareTo(context, other.upperBound.getBound());
                yield switch (upperToLower) {
                    case LESS -> {
                        ComparisonResult upper = this.upperBound.getBound().compareTo(context, other.upperBound.getBound());
                        yield switch (upper) {
                            case LESS -> MathSet.empty();
                            case EQUAL -> {
                                if (this.upperBound.getType() == BoundType.INCLUSIVE && other.upperBound.getType() == BoundType.EXCLUSIVE) {
                                    yield ExplicitSet.of(this.upperBound.getBound());
                                } else {
                                    yield MathSet.empty();
                                }
                            }
                            case GREATER -> new Interval(other.upperBound.getBound(), this.upperBound.getBound(),
                                    other.upperBound.getType().invert(), this.upperBound.getType());
                            case UNKNOWN, INCOMPARABLE -> new DifferenceSet(this, other);
                        };
                    }
                    case EQUAL -> {
                        BoundType lowerType = this.lowerBound.getType() == BoundType.INCLUSIVE
                                && other.upperBound.getType() == BoundType.EXCLUSIVE
                                ? BoundType.INCLUSIVE : BoundType.EXCLUSIVE;
                        yield new Interval(this.lowerBound.getBound(), this.upperBound.getBound(),
                                lowerType, this.upperBound.getType());
                    }
                    case GREATER -> this;
                    case UNKNOWN, INCOMPARABLE -> new DifferenceSet(this, other);
                };
            }
            case UNKNOWN, INCOMPARABLE -> new DifferenceSet(this, other);
        };
    }

    private static boolean isEmptyInterval(@NotNull Context context, @NotNull Interval interval) {
        ComparisonResult result = interval.lowerBound.getBound().compareTo(context, interval.upperBound.getBound());
        return result == ComparisonResult.EQUAL
                && (interval.lowerBound.getType() == BoundType.EXCLUSIVE || interval.upperBound.getType() == BoundType.EXCLUSIVE);
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        ArithmeticExpression evaluated = element.evaluate(context);
        return this.lowerBound.isInBound(context, evaluated) && this.upperBound.isInBound(context, evaluated);
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
        return this.isEmpty.test(context);
    }

    @Override
    public boolean isFinite() {
        return false;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        Interval interval = (Interval) object;
        return Objects.equals(this.lowerBound, interval.lowerBound) && Objects.equals(this.upperBound, interval.upperBound);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.lowerBound, this.upperBound);
    }

    @Override
    @NotNull
    public String toString() {
        return this.lowerBound.getSign() +
                this.lowerBound.getBound() +
                ", " +
                this.upperBound.getBound() +
                this.upperBound.getSign();
    }
}
