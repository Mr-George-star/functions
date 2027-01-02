package net.george.maths.api.basic;

import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.VariableExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

public class FractionExpression implements Expression, VariableExpression {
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
        if (numerator.isZero()) {
            return MathValue.ZERO;
        }
        if (numerator instanceof MathValue<?> a && denominator instanceof MathValue<?> b) {
            return MathValue.wrap(a.getFraction().divide(b.getFraction()));
        }
        return of(numerator, denominator);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression numerator = this.numerator.simplify();
        Expression denominator = this.denominator.simplify();
        if (numerator.isZero()) {
            return MathValue.ZERO;
        }
        if (numerator.equals(denominator)) {
            return MathValue.ONE;
        }
        if (denominator instanceof FractionExpression fraction) {
            return MultiplyExpression.of(this.numerator, fraction.reciprocal()).simplify();
        }
        return tryFindAvailableProportion(numerator, denominator).orElseGet(
                () -> of(numerator, denominator)
        );
    }

    @Override
    @NotNull
    public Expression expand() {
        Expression numerator = this.numerator.expand();
        Expression denominator = this.denominator.expand();
        if (numerator.isZero()) {
            return MathValue.ZERO;
        }
        return tryFindAvailableProportion(numerator, denominator).orElseGet(
                () -> of(numerator, denominator)
        );
    }

    @Override
    public boolean isConstant() {
        return this.numerator.isConstant() && this.denominator.isConstant();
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
    @NotNull
    public Expression getDenominatorProduct() {
        return this.denominator;
    }

    @Override
    public boolean containsAlgebra() {
        return VariableExpression.containsAlgebra(this.numerator) || VariableExpression.containsAlgebra(this.denominator);
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        if (VariableExpression.containsAlgebra(this.denominator)) {
            return OptionalInt.empty();
        }
        return this.numerator instanceof VariableExpression expression
                ? expression.getHighestDegree()
                : OptionalInt.of(0);
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        ObjectSet<SymbolValue> result = new ObjectArraySet<>();
        if (this.numerator instanceof VariableExpression variableNumerator) {
            result.addAll(variableNumerator.getVariables());
        }
        if (this.denominator instanceof VariableExpression variableDenominator) {
            result.addAll(variableDenominator.getVariables());
        }
        return ObjectSets.unmodifiable(result);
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
        StringBuilder builder = new StringBuilder();
        if (this.numerator instanceof FractionExpression) {
            builder.append('(').append(this.numerator).append(')');
        } else {
            builder.append(this.numerator);
        }
        builder.append(" / ");
        if (this.denominator instanceof FractionExpression) {
            builder.append('(').append(this.denominator).append(')');
        } else {
            builder.append(this.denominator);
        }
        return builder.toString();
    }
}
