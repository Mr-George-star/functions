package net.george.maths.api.basic;

import it.unimi.dsi.fastutil.objects.*;
import net.george.maths.api.VariableExpression;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class MonomialExpression implements Expression, VariableExpression, Monomial {
    private final MathValue<?> coefficient;
    private final Object2ObjectOpenHashMap<SymbolValue, Integer> powers;
    private final ObjectSet<PowerPair> powerSet;

    private MonomialExpression(@NotNull MathValue<?> coefficient, @NotNull Map<SymbolValue, Integer> powers) {
        this.coefficient = coefficient;
        this.powers = new Object2ObjectOpenHashMap<>(powers);
        ObjectSet<PowerPair> powerPairs = this.powers.entrySet().stream()
                .map(entry -> PowerPair.of(entry.getKey(), entry.getValue()))
                .collect(Collectors.toCollection(ObjectOpenHashSet::new));
        this.powerSet = ObjectSets.unmodifiable(powerPairs);
    }

    @NotNull
    public static Expression of(@NotNull MathValue<?> coefficient, @NotNull Map<SymbolValue, Integer> powers) {
        if (coefficient.isZero()) {
            return MathValue.ZERO;
        }
        if (SimplificationUtils.isOne(coefficient) && powers.size() == 1) {
            Map.Entry<SymbolValue, Integer> entry = powers.entrySet().iterator().next();
            return switch (entry.getValue()) {
                case 0 -> {
                    if (entry.getKey().isZero()) {
                        throw new ArithmeticException("0^0 is undefined");
                    } else {
                        yield MathValue.ONE;
                    }
                }
                case 1 -> entry.getKey();
                default -> PowerExpression.of(entry.getKey(), IntegerValue.of(entry.getValue()));
            };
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
            map.merge(pair.getBase(), pair.getExponent(), Math::addExact);
        }
        return of(coefficient, map);
    }

    @NotNull
    public static Expression of(@NotNull PowerPair... powers) {
        return of(MathValue.ONE, powers);
    }

    @Override
    @NotNull
    public Optional<MathValue<?>> getCoefficient() {
        return Optional.of(this.coefficient);
    }

    @Override
    @NotNull
    public Optional<ObjectSet<PowerPair>> getPowers() {
        return Optional.of(this.powerSet);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        if (context.isEmpty()) {
            return this;
        }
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
    public Expression expand() {
        return this;
    }

    @Override
    public boolean isConstant() {
        return this.powers.isEmpty();
    }

    @Override
    @NotNull
    public Expression negate() {
        return of(this.coefficient.negate(), this.powers);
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
    public Expression getDenominatorProduct() {
        return this.coefficient.getDenominatorProduct();
    }

    @Override
    public boolean containsAlgebra() {
        return !this.powers.isEmpty();
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        if (this.powers.isEmpty()) {
            return OptionalInt.of(0);
        } else {
            return OptionalInt.of(this.powers.values().stream().mapToInt(Integer::intValue).max().orElse(1));
        }
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        return this.powers.keySet();
    }

    @Override
    @NotNull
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
