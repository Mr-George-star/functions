package net.george.maths.api.basic.set;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class UnionSet implements MathSet {
    private final ObjectSet<MathSet> sets;

    private UnionSet(@NotNull List<MathSet> sets) {
        this.sets = new ObjectOpenHashSet<>(sets);
    }

    @NotNull
    public static UnionSet of(@NotNull List<MathSet> sets) {
        return new UnionSet(sets);
    }

    @NotNull
    public static UnionSet of(@NotNull MathSet... sets) {
        return of(Arrays.stream(sets).toList());
    }

    @NotNull
    ObjectSet<MathSet> getSets() {
        return this.sets;
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        return this.sets.stream().anyMatch(set -> set.contains(context, element));
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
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
    @NotNull
    public String toString() {
        return this.sets.stream().map(Object::toString).collect(Collectors.joining("∪"));
    }
}
