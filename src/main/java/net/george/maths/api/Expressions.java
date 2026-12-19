package net.george.maths.api;

import net.george.maths.api.utils.ComparisonResult;

public final class Expressions {
    public static ComparisonResult tryCompare(Context context, ArithmeticExpression left, ArithmeticExpression right) {
        if (!left.isComparable() || !right.isComparable()) {
            return ComparisonResult.INCOMPARABLE;
        } else {
            return left.compareTo(context, right);
        }
    }
}
