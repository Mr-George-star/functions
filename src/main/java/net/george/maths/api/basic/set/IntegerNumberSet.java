package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.value.IntegerValue;

public final class IntegerNumberSet implements MathSet {
    private static final IntegerNumberSet INSTANCE = new IntegerNumberSet();

    private IntegerNumberSet() {
    }

    public static IntegerNumberSet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        ArithmeticExpression evaluated = element.evaluate(context);
        return evaluated instanceof IntegerValue;
    }

    @Override
    public boolean isEmpty(Context context) {
        return false;
    }

    @Override
    public boolean isFinite() {
        return false;
    }

    @Override
    public String toString() {
        return "ℤ";
    }
}
