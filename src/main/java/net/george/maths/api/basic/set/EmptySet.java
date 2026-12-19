package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.TruthValue;

import java.util.List;

public final class EmptySet implements MathSet {
    private static final EmptySet INSTANCE = new EmptySet();

    private EmptySet() {
    }

    static EmptySet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        return false;
    }

    @Override
    public boolean isEmpty(Context context) {
        return true;
    }

    @Override
    public boolean isFinite() {
        return true;
    }

//    @Override
//    public TruthValue isSubsetOf(Context context, MathSet other) {
//        return TruthValue.TRUE;
//    }

    @Override
    public MathSet union(Context context, List<MathSet> sets) {
        if (sets.isEmpty()) {
            return of();
        }
        if (sets.size() == 1) {
            return sets.get(0);
        }
        return SetEvaluator.union(context, sets);
    }

    @Override
    public MathSet intersect(Context context, List<MathSet> sets) {
        return of();
    }

    @Override
    public MathSet subtract(Context context, List<MathSet> sets) {
        return of();
    }

    @Override
    public String toString() {
        return "∅";
    }
}
