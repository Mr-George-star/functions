package net.george.maths.api.basic;

import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.george.maths.api.AlgebraContainer;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;

public class MonomialExpression implements Expression, AlgebraContainer {
    private final MathValue<?> coefficient;
    private final Object2ObjectOpenHashMap<SymbolValue, Integer> powers;

    private MonomialExpression(@NotNull MathValue<?> coefficient, @NotNull Map<SymbolValue, Integer> powers) {
        this.coefficient = coefficient;
        this.powers = new Object2ObjectOpenHashMap<>(powers);
    }

    @NotNull
    public static Expression of(@NotNull MathValue<?> coefficient, @NotNull Map<SymbolValue, Integer> powers) {
        if (coefficient.isZero()) {
            return MathValue.ZERO;
        }

        Map<SymbolValue, Integer> finalPowers = new Object2ObjectOpenHashMap<>();
        for (Map.Entry<SymbolValue, Integer> entry : powers.entrySet()) {
            if (entry.getValue() == 0) {
                continue;
            }
            if (entry.getValue() < 0) {
                throw new IllegalArgumentException(
                        "Negative exponents are not supported by MonomialExpression. " +
                        "Use PowerExpression instead."
                );
            }
            finalPowers.put(entry.getKey(), entry.getValue());
        }

        if (finalPowers.isEmpty()) {
            return coefficient;
        } else {
            return new MonomialExpression(coefficient, finalPowers);
        }
    }

    @NotNull
    public static Expression of(@NotNull Map<SymbolValue, Integer> powers) {
        return of(MathValue.ONE, powers);
    }

    @NotNull
    public static Expression of(@NotNull MathValue<?> coefficient, @NotNull PowerPair... powers) {
        Map<SymbolValue, Integer> map = new Object2ObjectOpenHashMap<>();
        for (PowerPair pair : powers) {
            map.put(pair.getBase(), pair.getExponent());
        }
        return of(coefficient, map);
    }

    @NotNull
    public static Expression of(@NotNull PowerPair... powers) {
        return of(MathValue.ONE, powers);
    }

    @NotNull
    public MathValue<?> getCoefficient() {
        return this.coefficient;
    }

    @UnmodifiableView
    @NotNull
    public Map<SymbolValue, Integer> getPowers() {
        return Collections.unmodifiableMap(this.powers);
    }

    public int totalDegree() {
        return this.powers.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        List<Expression> expressions = new ArrayList<>();
        expressions.add(this.coefficient);
        Object2ObjectMaps.fastForEach(this.powers, entry ->
                expressions.add(PowerExpression.of(entry.getKey(), IntegerValue.of(entry.getValue())))
        );
        MultiplyExpression multiplication = MultiplyExpression.of(expressions);
        return multiplication.evaluate(context);
    }

    @Override
    @NotNull
    public Expression simplify() {
        return this;
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return ReciprocalExpression.of(this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        if (this.containsAlgebra()) {
            return Sign.UNKNOWN;
        } else {
            return this.coefficient.getSign();
        }
    }

    @Override
    @NotNull
    public Expression negate() {
        return of(this.coefficient.negate(), this.powers);
    }

    @Override
    public boolean containsAlgebra() {
        return !this.powers.isEmpty();
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("Monomial[");
        builder.append(this.coefficient);
        this.powers.forEach((symbol, integer) -> {
            builder.append(symbol);
            if (integer != 1) {
                builder.append("^");
                builder.append(integer);
            }
        });
        builder.append(']');
        return builder.toString();
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        MonomialExpression that = (MonomialExpression) another;
        return Objects.equals(this.coefficient, that.coefficient) && Objects.equals(this.powers, that.powers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.coefficient, this.powers);
    }
}
