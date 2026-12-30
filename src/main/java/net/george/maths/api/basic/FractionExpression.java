package net.george.maths.api.basic;

import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.SimplificationUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Optional;

public class FractionExpression implements Expression {
    private final Expression numerator;
    private final Expression denominator;

    private FractionExpression(@NotNull Expression numerator, @NotNull Expression denominator) {
        this.numerator = numerator;
        this.denominator = denominator;
    }

    @NotNull
    public static FractionExpression of(@NotNull Expression numerator, @NotNull Expression denominator) {
        if (denominator.simplify().isZero()) {
            throw new ArithmeticException("Denominator cannot be 0");
        }
        if (denominator.getSign().isDefinitelyNegative()) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }
        return new FractionExpression(numerator, denominator);
    }

    @NotNull
    public static FractionExpression reciprocal(@NotNull Expression expression) {
        return of(MathValue.ONE, expression);
    }

    @NotNull
    private static Optional<Expression> tryFindAvailableProportion(@NotNull Expression numerator, @NotNull Expression denominator) {
        Optional<Expression> proportion = SimplificationUtils.findProportion(
                ObjectLists.singleton(numerator),
                ObjectLists.singleton(denominator)
        );
        if (proportion.isPresent() && !proportion.get().isZero()) {
            return proportion;
        } else {
            return Optional.empty();
        }
    }

    @NotNull
    public Expression getNumerator() {
        return this.numerator;
    }

    @NotNull
    public Expression getDenominator() {
        return this.denominator;
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        Expression numerator = this.numerator.evaluate(context);
        Expression denominator = this.denominator.evaluate(context);
        return of(numerator, denominator);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression numerator = this.numerator.simplify();
        Expression denominator = this.denominator.simplify();
        return tryFindAvailableProportion(numerator, denominator).orElseGet(
                () -> of(numerator, denominator)
        );
    }

    @Override
    @NotNull
    public Expression expand() {
        Expression numerator = this.numerator.expand();
        Expression denominator = this.denominator.expand();
        return tryFindAvailableProportion(numerator, denominator).orElseGet(
                () -> of(numerator, denominator)
        );
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        if (this.numerator.isZero()) {
            throw new ArithmeticException("The fraction has a numerator of 0, cannot get the reciprocal!");
        }
        if (SimplificationUtils.isOne(this.numerator)) {
            return this.denominator;
        } else {
            return of(this.denominator, this.numerator);
        }
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.with(this.numerator.getSign(), this.denominator.getSign());
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        FractionExpression that = (FractionExpression) object;
        return Objects.equals(this.numerator, that.numerator) && Objects.equals(this.denominator, that.denominator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.numerator, this.denominator);
    }

    @Override
    @NotNull
    public String toString() {
        return this.numerator + " / " + this.denominator;
    }
}
