package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.*;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.feature.UnsupportedInEquation;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.Objects;
import java.util.OptionalInt;

public class FactorialExpression implements AlgebraicCalculation, UnsupportedInEquation {
    private final IntegerValue value;

    private FactorialExpression(@NotNull IntegerValue value) {
        if (value.getValue().intValueExact() > Config.maxFactorialArgument) {
            throw new IllegalArgumentException("The argument of a factorial calculation is too big!");
        }
        if (value.getValue().signum() < 0) {
            throw new ArithmeticException("Factorial of a negative integer is undefined!");
        }
        this.value = value;
    }

    @NotNull
    public static FactorialExpression of(@NotNull IntegerValue value) {
        return new FactorialExpression(value);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= this.value.getValue().intValueExact(); i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return MathValue.wrap(result, BigInteger.ONE);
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
        return true;
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.POSITIVE;
    }

    @Override
    public boolean containsAlgebra() {
        return false;
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        return OptionalInt.of(0);
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        return ObjectSets.emptySet();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        FactorialExpression that = (FactorialExpression) object;
        return Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.value);
    }

    @Override
    @NotNull
    public String toString() {
        return this.value + "!";
    }
}
