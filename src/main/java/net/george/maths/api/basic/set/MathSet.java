package net.george.maths.api.basic.set;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.TruthValue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public interface MathSet {
    static EmptySet empty() {
        return EmptySet.of();
    }

    static UniversalSet universal() {
        return UniversalSet.of();
    }

    boolean contains(Context context, ArithmeticExpression element);

    boolean isEmpty(Context context);

    boolean isFinite();

    default boolean isInfinite() {
        return !this.isFinite();
    }

//    TruthValue isSubsetOf(Context context, MathSet set);

    default MathSet union(Context context, List<MathSet> sets) {
        return SetEvaluator.union(context, Lists.newArrayList(Iterables.concat(Collections.singleton(this), sets)));
    }

    default MathSet union(Context context, MathSet... sets) {
        return this.union(context, Arrays.stream(sets).toList());
    }

    default MathSet intersect(Context context, List<MathSet> sets) {
        return SetEvaluator.intersect(context, Lists.newArrayList(Iterables.concat(Collections.singleton(this), sets)));
    }

    default MathSet intersect(Context context, MathSet... sets) {
        return this.intersect(context, Arrays.stream(sets).toList());
    }

    default MathSet subtract(Context context, List<MathSet> sets) {
        return SetEvaluator.subtract(context, Lists.newArrayList(Iterables.concat(Collections.singleton(this), sets)));
    }

    default MathSet subtract(Context context, MathSet... sets) {
        return this.subtract(context, Arrays.stream(sets).toList());
    }
}
