package net.george.maths.api.value;

import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.Fraction;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.Objects;

public final class RationalValue implements MathValue<Fraction> {
    private final Fraction fraction;

    private RationalValue(@NotNull Fraction fraction) {
        this.fraction = fraction;
    }

    @NotNull
    public static MathValue<?> of(@NotNull Fraction fraction) {
        if (fraction.getDenominator().signum() == 0) {
            return IntegerValue.of(fraction.getNumerator());
        }
        return new RationalValue(fraction);
    }

    @NotNull
    public static MathValue<?> of(@NotNull BigInteger numerator, @NotNull BigInteger denominator) {
        return of(Fraction.of(numerator, denominator));
    }

    @NotNull
    public static MathValue<?> of(long numerator, long denominator) {
        return of(Fraction.of(numerator, denominator));
    }

    @NotNull
    public static MathValue<?> of(@NotNull String decimal) {
        return of(Fraction.parse(decimal));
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
        return Sign.fromSignum(this.fraction.getNumerator().signum());
    }

    @Override
    public Fraction getValue() {
        return this.fraction;
    }

    @Override
    @NotNull
    public MathValue<?> negate() {
        return MathValue.wrap(this.fraction.negate());
    }

    @Override
    public Fraction getFraction() {
        return this.fraction;
    }

    @Override
    public boolean isOne() {
        return this.fraction.isOne();
    }

    @Override
    public String toString() {
        if (this.fraction.getDenominator().equals(BigInteger.ONE)) {
            return "Q(" + this.fraction.getNumerator() + ")";
        }

        return "Q(" + this.fraction.getNumerator() + " / " + this.fraction.getDenominator() + ")";
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        RationalValue that = (RationalValue) another;
        return Objects.equals(this.fraction, that.fraction);
    }

    @Override
    public int hashCode() {
        return this.fraction.hashCode();
    }
}
