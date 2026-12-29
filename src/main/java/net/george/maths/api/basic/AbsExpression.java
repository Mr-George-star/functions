package net.george.maths.api.basic;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.value.IntegerValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class AbsExpression implements Expression {
    protected final Expression value;

    protected AbsExpression(@NotNull Expression value) {
        this.value = value;
    }

    @NotNull
    public static AbsExpression of(@NotNull Expression value) {
        return new AbsExpression(value);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        Expression evaluated = this.value.evaluate(context);

        if (evaluated instanceof MathValue<?> mathValue) {
            if (mathValue.getSign().isNonNegative()) {
                return mathValue;
            } else {
                return mathValue.negate();
            }
        }
        return AbsExpression.of(evaluated);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression simplified = this.value.simplify();
        if (simplified.getSign().isNonNegative()) {
            return simplified;
        }
        if (simplified instanceof MathValue<?> mathValue) {
            if (mathValue.getSign().isNonNegative()) {
                return mathValue;
            } else {
                return mathValue.negate();
            }
        } else if (simplified instanceof AbsExpression) {
            return simplified;
        } else if (simplified instanceof PowerExpression power) {
            if (power.getExponent() instanceof IntegerValue exponent) {
                if (power.getBase() instanceof AbsExpression abs && exponent.getSign().isNonNegative()) {
                    return PowerExpression.of(abs, exponent);
                }
                if (power.getSign().isNonNegative()) {
                    return power;
                }
            }
        } else if (simplified instanceof MultiplyExpression multiply) {
            ObjectList<Expression> absTerms = new ObjectArrayList<>();
            for (Expression term : multiply.getTerms()) {
                absTerms.add(AbsExpression.of(term).simplify());
            }
            return MultiplyExpression.of(absTerms);
        }

        return AbsExpression.of(simplified);
    }

    @Override
    @NotNull
    public Expression expand() {
        return of(this.value.expand());
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return ReciprocalExpression.of(this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.NON_NEGATIVE;
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @NotNull
    public Expression getValue() {
        return this.value;
    }

    @Override
    @NotNull
    public String toString() {
        return "Abs[" + this.value + "]";
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        AbsExpression that = (AbsExpression) another;
        return Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.value);
    }
}
