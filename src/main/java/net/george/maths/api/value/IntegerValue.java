package net.george.maths.api.value;

import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.Fraction;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.Objects;

public sealed class IntegerValue implements MathValue<BigInteger> permits NaturalValue {
    protected final BigInteger value;

    IntegerValue(@NotNull BigInteger value) {
        this.value = value;
    }

    @NotNull
    public static IntegerValue of(@NotNull BigInteger value) {
        if (value.signum() >= 0) {
            return NaturalValue.of(value);
        } else {
            return new IntegerValue(value);
        }
    }

    @NotNull
    public static IntegerValue of(long value) {
        return of(BigInteger.valueOf(value));
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        return this;
    }

    @Override
    @NotNull
    public Expression simplify() {
        return this;
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.fromSignum(this.value.signum());
    }

    @Override
    public BigInteger getValue() {
        return this.value;
    }

    @Override
    @NotNull
    public MathValue<?> negate() {
        return MathValue.wrap(this.value.negate(), BigInteger.ONE);
    }

    @Override
    public Fraction getFraction() {
        return Fraction.of(this.value, BigInteger.ONE);
    }

    @Override
    public boolean isOne() {
        return this.value.equals(BigInteger.ONE);
    }

    @Override
    public String toString() {
        return "Z(" + this.value + ")";
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        IntegerValue that = (IntegerValue) another;
        return Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.value);
    }
}
