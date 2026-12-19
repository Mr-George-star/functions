package net.george.maths.api.basic.set;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class UnionSet implements MathSet {
    private final ObjectSet<MathSet> sets;

    private UnionSet(List<MathSet> sets) {
        this.sets = new ObjectOpenHashSet<>(sets);
    }

    public static UnionSet of(List<MathSet> sets) {
        return new UnionSet(sets);
    }

    public static UnionSet of(MathSet... sets) {
        return of(Arrays.stream(sets).toList());
    }

    ObjectSet<MathSet> getSets() {
        return this.sets;
    }

    @Override
    public boolean contains(Context context, ArithmeticExpression element) {
        return this.sets.stream().anyMatch(set -> set.contains(context, element));
    }

    @Override
    public boolean isEmpty(Context context) {
        return this.sets.isEmpty() || this.sets.stream().allMatch(set -> set.isEmpty(context));
    }

    @Override
    public boolean isFinite() {
        return this.sets.stream().allMatch(MathSet::isFinite);
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        UnionSet unionSet = (UnionSet) object;
        return Objects.equals(this.sets, unionSet.sets);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.sets);
    }

    @Override
    public String toString() {
        return this.sets.stream().map(Object::toString).collect(Collectors.joining("∪"));
    }
}
