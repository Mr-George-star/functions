package net.george.maths.api.utils;

import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Objects;

public final class Fraction implements Comparable<Fraction> {
    public static final Fraction ZERO = of(0, 1);
    public static final Fraction ONE = of(1, 1);

    private final BigInteger numerator;
    private final BigInteger denominator;

    private Fraction(@NotNull BigInteger numerator, @NotNull BigInteger denominator) {
        if (denominator.signum() == 0) {
            throw new ArithmeticException("Denominator cannot be 0");
        }
        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }
        this.numerator = numerator;
        this.denominator = denominator;
    }

    @NotNull
    public static Fraction of(@NotNull BigInteger numerator, @NotNull BigInteger denominator) {
        return new Fraction(numerator, denominator).reduce();
    }

    @NotNull
    public static Fraction of(long numerator, long denominator) {
        return of(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator));
    }

    @NotNull
    public static Fraction fromBigDecimal(@NotNull BigDecimal value) {
        return Fraction.of(value.unscaledValue(), BigInteger.TEN.pow(value.scale()));
    }

    @NotNull
    public static Fraction parse(@NotNull String decimal) {
        decimal = decimal.trim();
        boolean negative = decimal.startsWith("-");
        if (negative) {
            decimal = decimal.substring(1);
        }

        String[] parts = decimal.split("\\.");
        String integerPart = parts[0];
        String fractionalPart = parts.length > 1 ? parts[1] : "";

        int scale = fractionalPart.length();
        BigInteger denominator = BigInteger.TEN.pow(scale);

        BigInteger numerator = new BigInteger(integerPart)
                .multiply(denominator)
                .add(new BigInteger(fractionalPart.isEmpty() ? "0" : fractionalPart));

        if (negative) {
            numerator = numerator.negate();
        }

        return of(numerator, denominator);
    }

    @NotNull
    private static Fraction ofUnreduced(@NotNull BigInteger numerator, @NotNull BigInteger denominator) {
        return new Fraction(numerator, denominator);
    }

    @NotNull
    public static Fraction[] commonDenominator(@NotNull Fraction left, @NotNull Fraction right) {
        BigInteger den1 = left.getDenominator();
        BigInteger den2 = right.getDenominator();

        BigInteger gcd = den1.gcd(den2);
        BigInteger lcm = den1.divide(gcd).multiply(den2);

        BigInteger factor1 = lcm.divide(den1);
        BigInteger factor2 = lcm.divide(den2);

        BigInteger num1 = left.getNumerator().multiply(factor1);
        BigInteger num2 = right.getNumerator().multiply(factor2);

        Fraction leftCommon = Fraction.ofUnreduced(num1, lcm);
        Fraction rightCommon = Fraction.ofUnreduced(num2, lcm);

        return new Fraction[]{leftCommon, rightCommon};
    }

    @NotNull
    public BigInteger getNumerator() {
        return this.numerator;
    }

    @NotNull
    public BigInteger getDenominator() {
        return this.denominator;
    }

    @NotNull
    public Fraction negate() {
        return Fraction.of(this.numerator.negate(), this.denominator);
    }

    @NotNull
    public Fraction reciprocal() {
        if (this.numerator.signum() == 0) {
            throw new ArithmeticException("The fraction has a numerator of 0, cannot get the reciprocal!");
        }
        return Fraction.of(this.denominator, this.numerator);
    }

    @NotNull
    public Fraction reduce() {
        BigInteger numerator = this.numerator;
        BigInteger denominator = this.denominator;
        if (denominator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Denominator cannot be 0");
        }
        if (numerator.equals(BigInteger.ZERO)) {
            return ofUnreduced(BigInteger.ZERO, BigInteger.ONE);
        }

        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }
        BigInteger gcd = numerator.abs().gcd(denominator);
        return ofUnreduced(numerator.divide(gcd), denominator.divide(gcd));
    }

    public boolean isOne() {
        return this.numerator.equals(this.denominator);
    }

    public boolean isNegative() {
        return this.numerator.signum() < 0;
    }

    @NotNull
    public Fraction abs() {
        return Fraction.of(this.numerator.abs(), this.denominator.abs());
    }

    @NotNull
    public Fraction max(@NotNull Fraction another) {
        return this.compareTo(another) >= 0 ? this : another;
    }

    @NotNull
    public Fraction min(@NotNull Fraction another) {
        return this.compareTo(another) <= 0 ? this : another;
    }

    @NotNull
    public Fraction add(@NotNull Fraction fraction) {
        BigInteger leftN = this.numerator;
        BigInteger leftD = this.denominator;
        BigInteger rightN = fraction.numerator;
        BigInteger rightD = fraction.denominator;

        BigInteger numerator = leftN.multiply(rightD).add(rightN.multiply(leftD));
        BigInteger denominator = leftD.multiply(rightD);
        return Fraction.of(numerator, denominator);
    }

    @NotNull
    public Fraction subtract(@NotNull Fraction fraction) {
        return this.add(fraction.negate());
    }

    @NotNull
    public Fraction multiply(@NotNull Fraction fraction) {
        return Fraction.of(
                this.numerator.multiply(fraction.numerator),
                this.denominator.multiply(fraction.denominator)
        );
    }

    @NotNull
    public Fraction divide(@NotNull Fraction fraction) {
        return this.multiply(fraction.reciprocal());
    }

    @NotNull
    public Fraction power(@NotNull BigInteger exponent) {
        if (exponent.bitLength() > 31) {
            throw new ArithmeticException("The exponent is too big!");
        }

        if (exponent.signum() > 0) {
            return Fraction.of(this.numerator.pow(exponent.intValueExact()), this.denominator.pow(exponent.intValueExact()));
        } else if (exponent.signum() == 0) {
            return ONE;
        } else {
            return this.reciprocal().power(exponent.abs());
        }
    }

    @NotNull
    public BigDecimal toBigDecimal(int scale, @NotNull RoundingMode mode) {
        return new BigDecimal(this.numerator).divide(new BigDecimal(this.denominator), scale, mode);
    }

    public double toDouble() {
        return this.toBigDecimal(20, RoundingMode.HALF_UP).doubleValue();
    }

    @Override
    public String toString() {
        if (this.denominator.equals(BigInteger.ONE)) {
            return "Fraction(" + this.numerator + ")";
        }
        return "Fraction(" + this.numerator + " / " + this.denominator + ')';
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || getClass() != another.getClass()) {
            return false;
        }
        Fraction fraction = (Fraction) another;
        return Objects.equals(this.numerator, fraction.numerator) && Objects.equals(this.denominator, fraction.denominator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.numerator, this.denominator);
    }

    @Override
    public int compareTo(@NotNull Fraction other) {
        return this.numerator.multiply(other.denominator)
                .compareTo(other.numerator.multiply(this.denominator));
    }
}
