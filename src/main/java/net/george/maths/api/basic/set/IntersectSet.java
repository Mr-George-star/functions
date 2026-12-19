package net.george.maths.api.basic.set;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class IntersectSet implements MathSet {
    private final ObjectSet<MathSet> sets;

    private IntersectSet(List<MathSet> sets) {
        this.sets = new ObjectOpenHashSet<>(sets);
    }

    public static IntersectSet of(List<MathSet> sets) {
        return new IntersectSet(sets);
    }

    public static IntersectSet of(MathSet... sets) {
        return of(Arrays.stream(sets).toList());
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        return this.sets.stream().allMatch(set -> set.contains(context, element));
    }

    @Override
    public boolean isEmpty(Context context) {
        return this.sets.isEmpty() || this.sets.stream().anyMatch(set -> set.isEmpty(context));
    }

    @Override
    public boolean isFinite() {
        return this.sets.stream().anyMatch(MathSet::isFinite);
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        IntersectSet that = (IntersectSet) object;
        return Objects.equals(this.sets, that.sets);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.sets);
    }

    @Override
    public String toString() {
        return this.sets.stream().map(Object::toString).collect(Collectors.joining("∩"));
    }
}
