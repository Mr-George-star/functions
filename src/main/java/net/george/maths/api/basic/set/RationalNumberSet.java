package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.utils.TruthValue;

public final class RationalNumberSet implements MathSet {
    private static final RationalNumberSet INSTANCE = new RationalNumberSet();

    private RationalNumberSet() {
    }

    public static RationalNumberSet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        ArithmeticExpression evaluated = element.evaluate(context);
        return evaluated instanceof MathValue<?>;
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
        return "ℚ";
    }
}
