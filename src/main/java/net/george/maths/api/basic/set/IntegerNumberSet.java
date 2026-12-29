package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.value.IntegerValue;
import org.jetbrains.annotations.NotNull;

public final class IntegerNumberSet implements MathSet {
    private static final IntegerNumberSet INSTANCE = new IntegerNumberSet();

    private IntegerNumberSet() {
    }

    @NotNull
    public static IntegerNumberSet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        ArithmeticExpression evaluated = element.evaluate(context);
        return evaluated instanceof IntegerValue;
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
        return "ℤ";
    }
}
