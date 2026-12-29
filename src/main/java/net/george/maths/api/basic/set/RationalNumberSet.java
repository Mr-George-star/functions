package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.utils.TruthValue;
import org.jetbrains.annotations.NotNull;

public final class RationalNumberSet implements MathSet {
    private static final RationalNumberSet INSTANCE = new RationalNumberSet();

    private RationalNumberSet() {
    }

    @NotNull
    public static RationalNumberSet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        ArithmeticExpression evaluated = element.evaluate(context);
        return evaluated instanceof MathValue<?>;
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
        return false;
    }

    @Override
    public boolean isFinite() {
        return false;
    }

    @Override
    @NotNull
    public String toString() {
        return "ℚ";
    }
}
