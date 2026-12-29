package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class EmptySet implements MathSet {
    private static final EmptySet INSTANCE = new EmptySet();

    private EmptySet() {
    }

    @NotNull
    static EmptySet of() {
        return INSTANCE;
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        return false;
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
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
    @NotNull
    public MathSet union(@NotNull Context context, @NotNull List<MathSet> sets) {
        if (sets.isEmpty()) {
            return of();
        }
        if (sets.size() == 1) {
            return sets.get(0);
        }
        return SetEvaluator.union(context, sets);
    }

    @Override
    @NotNull
    public MathSet intersect(@NotNull Context context, @NotNull List<MathSet> sets) {
        return of();
    }

    @Override
    @NotNull
    public MathSet subtract(@NotNull Context context, @NotNull List<MathSet> sets) {
        return of();
    }

    @Override
    public String toString() {
        return "∅";
    }
}
