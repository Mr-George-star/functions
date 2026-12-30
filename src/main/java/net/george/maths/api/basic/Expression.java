package net.george.maths.api.basic;

import net.george.maths.api.Context;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.sign.Sign;
import org.jetbrains.annotations.NotNull;

public interface Expression extends ArithmeticExpression {
    @Override
    @NotNull
    Expression evaluate(@NotNull Context context);

    @Override
    @NotNull
    Expression simplify();

    @Override
    @NotNull
    Expression expand();

    @NotNull
    default Expression reciprocal() {
        return FractionExpression.reciprocal(this);
    }

    @NotNull
    Expression negate();

    @NotNull
    Sign getSign();

    default boolean isZero() {
        return this.getSign().isZero();
    }

    @Override
    default boolean isComparable() {
        return true;
    }
}
