package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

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

    BoundType(@NotNull String lowerSign, @NotNull String upperSign, @NotNull Determination determination) {
        this.lowerSign = lowerSign;
        this.upperSign = upperSign;
        this.determination = determination;
    }

    @NotNull
    public String getLowerSign() {
        return this.lowerSign;
    }

    @NotNull
    public String getUpperSign() {
        return this.upperSign;
    }

    public boolean isInBound(@NotNull Context context, boolean isUpper, @NotNull ArithmeticExpression bound, @NotNull ArithmeticExpression value) {
        return this.determination.isInBound(context, isUpper, bound, value);
    }

    @NotNull
    public BoundType combineForUnion(@NotNull BoundType other) {
        return this == INCLUSIVE || other == INCLUSIVE
                ? INCLUSIVE
                : EXCLUSIVE;
    }

    @NotNull
    public BoundType combineForIntersection(@NotNull BoundType other) {
        return this == EXCLUSIVE || other == EXCLUSIVE
                ? EXCLUSIVE
                : INCLUSIVE;
    }

    @NotNull
    public BoundType invert() {
        return this == INCLUSIVE ? EXCLUSIVE : INCLUSIVE;
    }

    @Override
    @NotNull
    public String toString() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @FunctionalInterface
    interface Determination {
        boolean isInBound(@NotNull Context context, boolean isUpper, @NotNull ArithmeticExpression bound, @NotNull ArithmeticExpression value);
    }
}
