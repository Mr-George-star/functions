package net.george.maths.api;

import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

public interface ArithmeticExpression {
    @NotNull
    static UnsupportedOperationException incomparableExpression() {
        return new UnsupportedOperationException("Do not incorrectly compare incomparable arithmetic expression");
    }

    @NotNull
    static ComparisonResult compare(@NotNull Context context, @NotNull ArithmeticExpression left, @NotNull ArithmeticExpression right) {
        if (right instanceof InfinityExpression infinity) {
            return infinity.isPositive() ? ComparisonResult.LESS : ComparisonResult.GREATER;
        }
        ArithmeticExpression evaluated = right.evaluate(context);
        if (evaluated == right) {
            return ComparisonResult.UNKNOWN;
        }
        return left.evaluate(context).compareTo(context, evaluated);
    }

    @NotNull
    ArithmeticExpression evaluate(@NotNull Context context);

    @NotNull
    ArithmeticExpression simplify();

    @NotNull
    ArithmeticExpression expand();

    boolean isConstant();

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    boolean isComparable();

    @NotNull
    default ComparisonResult compareTo(@NotNull Context context, @NotNull ArithmeticExpression other) {
        return compare(context, this, other);
    }
}
