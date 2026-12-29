package net.george.maths.api.basic.set;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public final class SetEvaluator {
    private SetEvaluator() {
    }

    @NotNull
    public static MathSet union(@NotNull Context context, @NotNull List<MathSet> sets) {
        if (sets.isEmpty()) {
            throw new IllegalArgumentException("Cannot union an empty list");
        }
        List<MathSet> flattenSets = new ObjectArrayList<>();
        for (MathSet set : sets) {
            if (set instanceof UnionSet unionSet) {
                flattenSets.addAll(unionSet.getSets());
            } else {
                flattenSets.add(set);
            }
        }
        List<MathSet> finalSets = new ObjectArrayList<>(flattenSets);
        boolean changed;
        do {
            changed = false;
            for (int i = 0; i < finalSets.size(); i++) {
                MathSet set = finalSets.get(i);
                if (set instanceof DifferenceSet differenceSet && finalSets.contains(differenceSet.getOthers())) {
                    finalSets.set(i, differenceSet.getMinuend());
                    changed = true;
                }
            }
        } while (changed);

        List<ArithmeticExpression> values = new ObjectArrayList<>();
        List<Interval> intervals = new ObjectArrayList<>();
        List<MathSet> unsimplifiableSets = new ObjectArrayList<>();
        for (MathSet set : new ObjectOpenHashSet<>(finalSets)) {
            if (set instanceof UniversalSet) {
                return MathSet.universal();
            } else if (set instanceof ExplicitSet explicitSet) {
                values.addAll(explicitSet.getElements());
            } else if (set instanceof Interval interval) {
                if (!interval.isEmpty(context)) {
                    intervals.add(interval);
                }
            } else if (!set.isEmpty(context)) {
                unsimplifiableSets.add(set);
            }
        }

        List<Interval> sortable = new ObjectArrayList<>();
        List<Interval> unsortable = new ObjectArrayList<>();
        boolean[] canSort = new boolean[intervals.size()];
        Arrays.fill(canSort, true);
        for (int i = 0; i < intervals.size(); i++) {
            for (int j = i + 1; j < intervals.size(); j++) {
                ComparisonResult result = intervals.get(i).getLowerBound().getBound()
                        .compareTo(context, intervals.get(j).getLowerBound().getBound());
                if (result != ComparisonResult.LESS && result != ComparisonResult.EQUAL && result != ComparisonResult.GREATER) {
                    canSort[i] = false;
                    canSort[j] = false;
                }
            }
        }
        for (int i = 0; i < intervals.size(); i++) {
            (canSort[i] ? sortable : unsortable).add(intervals.get(i));
        }
        sortable.sort((a, b) -> a.getLowerBound().getBound()
                .compareTo(context, b.getLowerBound().getBound()).toComparable());

        List<Interval> merged = new ObjectArrayList<>();
        for (Interval interval : sortable) {
            if (merged.isEmpty()) {
                merged.add(interval);
                continue;
            }
            int previousIndex = merged.size() - 1;
            Interval previous = merged.get(previousIndex);
            if (previous.canAggregate(context, interval)) {
                merged.set(previousIndex, previous.merge(context, interval));
            } else {
                merged.add(interval);
            }
        }
        values.removeIf(value -> merged.stream().anyMatch(interval -> interval.contains(context, value)));
        List<MathSet> result = new ObjectArrayList<>();
        if (!values.isEmpty()) {
            result.add(ExplicitSet.of(values));
        }
        result.addAll(merged);
        result.addAll(unsimplifiableSets);
        result.addAll(unsortable);
        if (result.isEmpty()) {
            return MathSet.empty();
        } else if (result.size() == 1) {
            return result.get(0);
        } else {
            return UnionSet.of(result);
        }
    }

    @NotNull
    public static MathSet intersect(@NotNull Context context, @NotNull List<MathSet> sets) {
        if (sets.isEmpty()) {
            throw new IllegalArgumentException("Cannot intersect an empty list");
        }
        for (int i = 0; i < sets.size(); i++) {
            if (sets.get(i) instanceof UnionSet unionSet) {
                List<MathSet> results = new ObjectArrayList<>();
                for (MathSet member : unionSet.getSets()) {
                    List<MathSet> newSets = new ObjectArrayList<>(sets);
                    newSets.set(i, member);
                    results.add(intersect(context, newSets));
                }
                return union(context, results);
            }
        }
        List<ExplicitSet> explicitSets = new ObjectArrayList<>();
        List<Interval> intervals = new ObjectArrayList<>();
        List<MathSet> remainingSets = new ObjectArrayList<>();
        for (MathSet set : sets) {
            if (set.isEmpty(context)) {
                return MathSet.empty();
            }
            if (set instanceof UniversalSet) {
                continue;
            }
            if (set instanceof ExplicitSet explicitSet) {
                explicitSets.add(explicitSet);
            } else if (set instanceof Interval interval) {
                intervals.add(interval);
            } else {
                remainingSets.add(set);
            }
        }
        if (explicitSets.isEmpty() && intervals.isEmpty() && remainingSets.isEmpty()) {
            return MathSet.universal();
        }

        if (!explicitSets.isEmpty()) {
            ExplicitSet smallest = explicitSets.stream()
                    .min(Comparator.comparingInt(set -> set.getElements().size()))
                    .orElseThrow();
            List<ArithmeticExpression> values = new ObjectArrayList<>(smallest.getElements());
            values.removeIf(value ->
                    !explicitSets.stream().allMatch(set -> set.contains(context, value)) ||
                    !intervals.stream().allMatch(interval -> interval.contains(context, value)) ||
                    !remainingSets.stream().allMatch(set -> set.contains(context, value))
            );
            return values.isEmpty() ? MathSet.empty() : ExplicitSet.of(values);
        }
        if (!intervals.isEmpty()) {
            Interval result = intervals.get(0);
            boolean unsolvable = false;
            for (int i = 1; i < intervals.size(); i++) {
                Interval current = intervals.get(i);
                if (unsolvable) {
                    remainingSets.add(current);
                    continue;
                }
                MathSet intersection = result.intersect(context, current);
                if (intersection.isEmpty(context)) {
                    return MathSet.empty();
                }
                if (intersection instanceof Interval interval) {
                    result = interval;
                } else {
                    unsolvable = true;
                    remainingSets.add(intersection);
                }
            }
            if (!unsolvable) {
                remainingSets.add(result);
            }
        }
        if (remainingSets.isEmpty()) {
            return MathSet.empty();
        } else if (remainingSets.size() == 1) {
            return remainingSets.get(0);
        } else {
            return IntersectSet.of(remainingSets);
        }
    }

    @NotNull
    public static MathSet subtract(@NotNull Context context, @NotNull List<MathSet> sets) {
        if (sets.isEmpty()) {
            throw new IllegalArgumentException("Cannot subtract an empty list");
        }
        MathSet minuend = sets.get(0);
        if (minuend.isEmpty(context)) {
            return MathSet.empty();
        }
        List<MathSet> remainingSets = new ObjectArrayList<>();
        for (int i = 1; i < sets.size(); i++) {
            MathSet set = sets.get(i);
            if (set.isEmpty(context)) {
                continue;
            }
            if (set instanceof UniversalSet) {
                return MathSet.empty();
            }
            if (set instanceof ExplicitSet explicitSet) {
                boolean intersects = false;
                for (ArithmeticExpression element : explicitSet.getElements()) {
                    if (minuend.contains(context, element)) {
                        intersects = true;
                        break;
                    }
                }
                if (intersects) {
                    remainingSets.add(set);
                }
                continue;
            }
            remainingSets.add(set);
        }
        if (remainingSets.isEmpty()) {
            return minuend;
        }
        MathSet union = union(context, remainingSets);

        if (minuend instanceof UnionSet unionSet) {
            List<MathSet> results = new ObjectArrayList<>();
            for (MathSet member : unionSet.getSets()) {
                results.add(subtract(context, List.of(member, union)));
            }
            return union(context, results);
        }
        if (union instanceof UnionSet unionSet) {
            List<MathSet> beingCalculated = new ObjectArrayList<>();
            for (MathSet set : unionSet.getSets()) {
                beingCalculated.add(subtract(context, List.of(minuend, set)));
            }
            return intersect(context, beingCalculated);
        }
        if (minuend instanceof ExplicitSet explicitMinuend) {
            Set<ArithmeticExpression> elements = new ObjectOpenHashSet<>(explicitMinuend.getElements());
            elements.removeIf(element -> union.contains(context, element));
            if (elements.isEmpty()) {
                return MathSet.empty();
            } else {
                return ExplicitSet.of(elements);
            }
        } else if (minuend instanceof Interval intervalMinuend) {
            if (union instanceof Interval explicitUnion) {
                return intervalMinuend.subtract(context, explicitUnion);
            } else {
                return new DifferenceSet(intervalMinuend, union);
            }
        } else {
            return new DifferenceSet(minuend, union);
        }
    }
}
