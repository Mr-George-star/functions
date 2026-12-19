package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.TruthValue;

public final class UniversalSet implements MathSet {
    private static final UniversalSet INSTANCE = new UniversalSet();

    private UniversalSet() {
    }

    static UniversalSet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        return true;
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
//    public TruthValue isSubsetOf(Context context, MathSet other) {
//        return other instanceof UniversalSet ? TruthValue.TRUE : TruthValue.FALSE;
//    }

    @Override
    public String toString() {
        return "U";
    }
}
