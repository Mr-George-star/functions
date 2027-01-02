package net.george.maths.api.utils;

import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Monomial;
import net.george.maths.api.basic.MonomialExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

@NonExtendable
public class ExpressionComparator implements Comparator<Expression> {
    public static final ExpressionComparator INSTANCE = new ExpressionComparator();

    private ExpressionComparator() {
    }

    @Override
    public int compare(@NotNull Expression left, @NotNull Expression right) {
        if (left == right) {
            return 0;
        }
        int typeComparison = Integer.compare(getTypeOrder(left), getTypeOrder(right));
        if (typeComparison != 0) {
            return typeComparison;
        }
        return compareSameType(left, right);
    }

    private static int getTypeOrder(@NotNull Expression expression) {
        if (expression instanceof MathValue<?>) return 0;
        if (expression instanceof MonomialExpression) return 1;
        if (expression instanceof PowerExpression) return 2;
        if (expression instanceof SymbolValue) return 3;
        if (expression instanceof MultiplyExpression) return 4;
        if (expression instanceof AddExpression) return 5;
        return 6;
    }

    private static int compareSameType(@NotNull Expression left, @NotNull Expression right) {
        if (left instanceof MathValue<?> a && right instanceof MathValue<?> b) {
            return a.compareTo(Context.create(), b).toComparable();
        }
        if (left instanceof Monomial a && right instanceof Monomial b && a.isMonomialized() && b.isMonomialized()) {
            return compareMonomials(a, b);
        }
        if (left instanceof MultiplyExpression a && right instanceof MultiplyExpression b) {
            return compareTerms(a.getTerms(), b.getTerms());
        }
        if (left instanceof AddExpression a && right instanceof AddExpression b) {
            return compareTerms(a.getTerms(), b.getTerms());
        }
        return left.toString().compareTo(right.toString());
    }

    private static int compareMonomials(@NotNull Monomial left, @NotNull Monomial right) {
        assert left.isMonomialized();
        assert right.isMonomialized();
        int comparison = Integer.compare(right.getTotalDegree(), left.getTotalDegree());
        if (comparison != 0) {
            return comparison;
        }
        TreeSet<SymbolValue> symbols = new TreeSet<>(Comparator.comparing(SymbolValue::toString));
        symbols.addAll(left.getPowers().orElseThrow().stream().map(PowerPair::getBase).toList());
        symbols.addAll(right.getPowers().orElseThrow().stream().map(PowerPair::getBase).toList());
        for (SymbolValue symbol : symbols) {
            comparison = Integer.compare(right.getPower(symbol), left.getPower(symbol));
            if (comparison != 0) {
                return comparison;
            }
        }
        return left.getCoefficient().orElseThrow()
                .compareTo(Context.create(), right.getCoefficient().orElseThrow())
                .toComparable();
    }

    private static int compareTerms(@NotNull List<Expression> left, @NotNull List<Expression> right) {
        int commonSize = Math.min(left.size(), right.size());
        for (int i = 0; i < commonSize; i++) {
            int comparison = INSTANCE.compare(left.get(i), right.get(i));
            if (comparison != 0) {
                return comparison;
            }
        }
        return Integer.compare(left.size(), right.size());
    }
}
