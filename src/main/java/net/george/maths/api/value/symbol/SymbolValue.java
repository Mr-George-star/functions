package net.george.maths.api.value.symbol;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.*;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.Monomial;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.PowerPair;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Optional;

@SuppressWarnings("unused")
public final class SymbolValue extends AbstractSymbolValue implements Monomial {
    public static final SymbolValue X = of("x");
    public static final SymbolValue Y = of("y");
    public static final SymbolValue Z = of("z");
    public static final SymbolValue M = of("m");
    public static final SymbolValue K = of("k");
    public static final SymbolValue I = of("i");
    public static final SymbolValue S = of("s");
    public static final SymbolValue N = of("n");

    private final String name;
    private final ObjectSet<PowerPair> powerSet;

    private SymbolValue(@NotNull String name) {
        this.name = name;
        this.powerSet = ObjectSets.singleton(PowerPair.of(this));
    }

    @NotNull
    public static SymbolValue of(@NotNull String name) {
        return new SymbolValue(name);
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Override
    @NotNull
    public Optional<MathValue<?>> getCoefficient() {
        return Optional.of(MathValue.ONE);
    }

    @Override
    @NotNull
    public Optional<ObjectSet<PowerPair>> getPowers() {
        return Optional.of(this.powerSet);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        return context.getValue(this).orElse(this);
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return ReciprocalExpression.of(this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.UNKNOWN;
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    @NotNull
    public String toString() {
        return "Symbol(" + this.name + ')';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        SymbolValue that = (SymbolValue) object;
        return Objects.equals(this.name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name);
    }
}
