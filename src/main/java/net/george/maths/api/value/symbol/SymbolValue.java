package net.george.maths.api.value.symbol;

import net.george.maths.api.*;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.sign.Sign;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Map;
import java.util.Objects;

@SuppressWarnings("unused")
public final class SymbolValue extends AbstractSymbolValue {
    public static final SymbolValue X = of("x");
    public static final SymbolValue Y = of("y");
    public static final SymbolValue Z = of("z");
    public static final SymbolValue M = of("m");
    public static final SymbolValue K = of("k");
    public static final SymbolValue I = of("i");
    public static final SymbolValue S = of("s");
    public static final SymbolValue N = of("n");

    private final String name;

    private SymbolValue(@NotNull String name) {
        this.name = name;
    }

    @NotNull
    public static SymbolValue of(@NotNull String name) {
        return new SymbolValue(name);
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @UnmodifiableView
    @NotNull
    public Map<SymbolValue, Integer> toPowerMap() {
        return Map.of(this, 1);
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
