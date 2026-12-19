package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.ComparisonResult;

import java.util.Locale;

public enum BoundType {
    INCLUSIVE("[", "]", (context, isUpper, bound, value) -> {
        ComparisonResult result = value.compareTo(context, bound);
        return result == ComparisonResult.EQUAL || result == (isUpper ? ComparisonResult.LESS : ComparisonResult.GREATER);
    }),
    EXCLUSIVE("(", ")", (context, isUpper, bound, value) -> {
        ComparisonResult result = value.compareTo(context, bound);
        return result == (isUpper ? ComparisonResult.LESS : ComparisonResult.GREATER);
    });

    private final String lowerSign;
    private final String upperSign;
    private final Determination determination;

    BoundType(String lowerSign, String upperSign, Determination determination) {
        this.lowerSign = lowerSign;
        this.upperSign = upperSign;
        this.determination = determination;
    }

    public String getLowerSign() {
        return this.lowerSign;
    }

    public String getUpperSign() {
        return this.upperSign;
    }

    public boolean isInBound(Context context, boolean isUpper, ArithmeticExpression bound, ArithmeticExpression value) {
        return this.determination.isInBound(context, isUpper, bound, value);
    }

    public BoundType combineForUnion(BoundType other) {
        return this == INCLUSIVE || other == INCLUSIVE
                ? INCLUSIVE
                : EXCLUSIVE;
    }

    public BoundType combineForIntersection(BoundType other) {
        return this == EXCLUSIVE || other == EXCLUSIVE
                ? EXCLUSIVE
                : INCLUSIVE;
    }

    public BoundType invert() {
        return this == INCLUSIVE ? EXCLUSIVE : INCLUSIVE;
    }

    @Override
    public String toString() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @FunctionalInterface
    interface Determination {
        boolean isInBound(Context context, boolean isUpper, ArithmeticExpression bound, ArithmeticExpression value);
    }
}
