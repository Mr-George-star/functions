package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.TruthValue;
import net.george.maths.api.value.NaturalValue;

import java.util.Objects;

public final class NaturalNumberSet implements MathSet {
    private static final NaturalNumberSet POSITIVE = new NaturalNumberSet(false);
    private static final NaturalNumberSet NON_NEGATIVE = new NaturalNumberSet(true);

    private final boolean containsZero;

    private NaturalNumberSet(boolean containsZero) {
        this.containsZero = containsZero;
    }

    public static NaturalNumberSet positive() {
        return POSITIVE;
    }

    public static NaturalNumberSet nonNegative() {
        return NON_NEGATIVE;
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        ArithmeticExpression evaluated = element.evaluate(context);
        if (evaluated instanceof NaturalValue natural) {
            return this.containsZero || !natural.isZero();
        } else {
            return false;
        }
    }

    @Override
    public boolean isEmpty(Context context) {
        return false;
    }

    @Override
    public boolean isFinite() {
        return false;
    }

//    @Override
//    public TruthValue isSubsetOf(Context context, MathSet set) {
//        if (set instanceof NaturalNumberSet || set instanceof IntegerNumberSet || set instanceof RationalNumberSet || set instanceof UniversalSet) {
//            return TruthValue.TRUE;
//        }
//        if (set instanceof EmptySet || set instanceof ExplicitSet) {
//            return TruthValue.FALSE;
//        }
//    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        NaturalNumberSet that = (NaturalNumberSet) object;
        return this.containsZero == that.containsZero;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.containsZero);
    }

    @Override
    public String toString() {
        return this.containsZero ? "ℕ" : "ℕ*";
    }
}
