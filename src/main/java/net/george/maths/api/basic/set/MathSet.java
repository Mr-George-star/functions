package net.george.maths.api.basic.set;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public interface MathSet {
    @NotNull
    static EmptySet empty() {
        return EmptySet.of();
    }

    @NotNull
    static UniversalSet universal() {
        return UniversalSet.of();
    }

    boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element);

    boolean isEmpty(@NotNull Context context);

    boolean isFinite();

    default boolean isInfinite() {
        return !this.isFinite();
    }

//    TruthValue isSubsetOf(Context context, MathSet set);

    @NotNull
    default MathSet union(@NotNull Context context, @NotNull List<MathSet> sets) {
        return SetEvaluator.union(context, Lists.newArrayList(Iterables.concat(Collections.singleton(this), sets)));
    }

    @NotNull
    default MathSet union(@NotNull Context context, @NotNull MathSet... sets) {
        return this.union(context, Arrays.stream(sets).toList());
    }

    @NotNull
    default MathSet intersect(@NotNull Context context, @NotNull List<MathSet> sets) {
        return SetEvaluator.intersect(context, Lists.newArrayList(Iterables.concat(Collections.singleton(this), sets)));
    }

    @NotNull
    default MathSet intersect(@NotNull Context context, @NotNull MathSet... sets) {
        return this.intersect(context, Arrays.stream(sets).toList());
    }

    @NotNull
    default MathSet subtract(@NotNull Context context, @NotNull List<MathSet> sets) {
        return SetEvaluator.subtract(context, Lists.newArrayList(Iterables.concat(Collections.singleton(this), sets)));
    }

    @NotNull
    default MathSet subtract(@NotNull Context context, @NotNull MathSet... sets) {
        return this.subtract(context, Arrays.stream(sets).toList());
    }
}
