package net.george.maths.api;

import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

public interface ArithmeticExpression {
    static UnsupportedOperationException incomparableExpression() {
        return new UnsupportedOperationException("Do not incorrectly compare incomparable arithmetic expression");
    }

    @NotNull
    ArithmeticExpression evaluate(Context context);

    @NotNull
    ArithmeticExpression simplify();

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    boolean isComparable();

    default ComparisonResult compareTo(Context context, ArithmeticExpression other) {
        if (other instanceof InfinityExpression infinity) {
            return infinity.isPositive() ? ComparisonResult.LESS : ComparisonResult.GREATER;
        }
        ArithmeticExpression evaluated = other.evaluate(context);
        if (evaluated == other) {
            return ComparisonResult.UNKNOWN;
        }
        return this.evaluate(context).compareTo(context, evaluated);
    }
}
