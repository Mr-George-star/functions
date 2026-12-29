package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.TruthValue;
import org.jetbrains.annotations.NotNull;

public final class UniversalSet implements MathSet {
    private static final UniversalSet INSTANCE = new UniversalSet();

    private UniversalSet() {
    }

    @NotNull
    static UniversalSet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        return true;
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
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
    @NotNull
    public String toString() {
        return "U";
    }
}
