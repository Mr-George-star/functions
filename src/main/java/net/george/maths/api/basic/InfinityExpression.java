package net.george.maths.api.basic;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.feature.UnsupportedInEquation;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class InfinityExpression implements ArithmeticExpression, UnsupportedInEquation {
    private static final InfinityExpression POSITIVE_INFINITY = new InfinityExpression(true);
    private static final InfinityExpression NEGATIVE_INFINITY = new InfinityExpression(false);

    private final boolean positive;

    private InfinityExpression(boolean positive) {
        this.positive = positive;
    }

    @NotNull
    public static InfinityExpression positive() {
        return POSITIVE_INFINITY;
    }

    @NotNull
    public static InfinityExpression negative() {
        return NEGATIVE_INFINITY;
    }

    public boolean isPositive() {
        return this.positive;
    }

    @Override
    @NotNull
    public ArithmeticExpression evaluate(@NotNull Context context) {
        throw new ArithmeticException("Infinity cannot be evaluated as a finite value");
    }

    @Override
    @NotNull
    public ArithmeticExpression simplify() {
        return this;
    }

    @Override
    @NotNull
    public ArithmeticExpression expand() {
        return this;
    }

    @Override
    public boolean isConstant() {
        return true;
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    @NotNull
    public ComparisonResult compareTo(@NotNull Context context, @NotNull ArithmeticExpression other) {
        if (other instanceof InfinityExpression otherInf) {
            if (this.positive) {
                return otherInf.positive ? ComparisonResult.EQUAL : ComparisonResult.GREATER;
            } else {
                return otherInf.positive ? ComparisonResult.LESS : ComparisonResult.EQUAL;
            }
        } else {
            if (this.positive) {
                return ComparisonResult.GREATER;
            } else {
                return ComparisonResult.LESS;
            }
        }
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        InfinityExpression that = (InfinityExpression) object;
        return this.positive == that.positive;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.positive);
    }

    @Override
    @NotNull
    public String toString() {
        return this.isPositive() ? "∞" : "-∞";
    }
}
