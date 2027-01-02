package net.george.maths.api;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.basic.Monomial;
import net.george.maths.api.utils.ComparisonResult;
import net.george.maths.api.utils.Fraction;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.NaturalValue;
import net.george.maths.api.value.RationalValue;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.Optional;

public interface MathValue<T> extends Expression, Monomial {
    MathValue<BigInteger> ZERO = NaturalValue.of(BigInteger.ZERO);
    MathValue<BigInteger> ONE = NaturalValue.of(BigInteger.ONE);
    MathValue<BigInteger> NEGATIVE_ONE = IntegerValue.of(-1);

    @NotNull
    static MathValue<?> wrap(long value) {
        return wrap(Fraction.of(value, 1));
    }

    @NotNull
    static MathValue<?> wrap(@NotNull Fraction fraction) {
        return wrap(fraction.getNumerator(), fraction.getDenominator());
    }

    @NotNull
    static MathValue<?> wrap(@NotNull BigInteger numerator, @NotNull BigInteger denominator) {
        if (denominator.equals(BigInteger.ONE)) {
            return switch (numerator.signum()) {
                case 1 -> NaturalValue.of(numerator);
                case 0 -> ZERO;
                case -1 -> IntegerValue.of(numerator);
                default -> throw new IllegalStateException("Unexpected value: " + numerator.signum());
            };
        } else {
            return RationalValue.of(numerator, denominator);
        }
    }

    @Override
    @NotNull
    default Expression evaluate(@NotNull Context context) {
        return this;
    }

    @Override
    @NotNull
    default Expression simplify() {
        return this;
    }

    @Override
    @NotNull
    default Expression expand() {
        return this;
    }

    @Override
    default boolean isConstant() {
        return true;
    }

    @Override
    @NotNull
    default Expression reciprocal() {
        return wrap(this.getFraction().reciprocal());
    }

    @NotNull
    T getValue();

    @Override
    @NotNull
    MathValue<?> negate();

    @NotNull
    Fraction getFraction();

    boolean isOne();

    @Override
    @NotNull
    default ComparisonResult compareTo(@NotNull Context context, @NotNull ArithmeticExpression other) {
        if (other instanceof MathValue<?> mathValue) {
            return ComparisonResult.fromComparable(this.getFraction().compareTo(mathValue.getFraction()));
        } else if (other instanceof InfinityExpression infinity) {
            return infinity.isPositive() ? ComparisonResult.LESS : ComparisonResult.GREATER;
        }
        ArithmeticExpression evaluated = other.evaluate(context);
        if (evaluated == other) {
            return ComparisonResult.UNKNOWN;
        }
        return this.compareTo(context, evaluated);
    }

    @Override
    @NotNull
    default Optional<MathValue<?>> getCoefficient() {
        return Optional.of(this);
    }

    @Override
    @NotNull
    default Optional<ObjectSet<PowerPair>> getPowers() {
        return Optional.of(ObjectSets.emptySet());
    }
}
