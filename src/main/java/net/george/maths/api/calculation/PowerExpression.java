package net.george.maths.api.calculation;

import net.george.maths.api.*;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.calculation.evaluator.EvaluationContext;
import net.george.maths.api.calculation.evaluator.Evaluator;
import net.george.maths.api.calculation.evaluator.Evaluators;
import net.george.maths.api.calculation.evaluator.PowerEvaluator;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.sign.SignEvaluator;
import net.george.maths.api.utils.Fraction;
import net.george.maths.api.basic.AbsExpression;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.RationalValue;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

public class PowerExpression implements DelegatedCalculation {
    private final Expression base;
    private final Expression exponent;

    private PowerExpression(@NotNull Expression base, @NotNull Expression exponent) {
        this.base = base;
        this.exponent = exponent;
    }

    @NotNull
    public static PowerExpression of(@NotNull Expression base, @NotNull Expression exponent) {
        return new PowerExpression(base, exponent);
    }

    @NotNull
    public Expression getBase() {
        return this.base;
    }

    @NotNull
    public Expression getExponent() {
        return this.exponent;
    }

    @NotNull
    @Override
    public Expression then(@NotNull Context context, @NotNull Expression evaluated) {
        if (evaluated instanceof PowerExpression power) {
            return simplify(power);
        } else {
            return evaluated;
        }
    }

    @NotNull
    @Override
    public Evaluator getEvaluator() {
        return Evaluators.POWER;
    }

    @NotNull
    @Override
    public EvaluationContext createContext(@NotNull Context context) {
        return EvaluationContext.wrap(context, List.of(this.base, this.exponent));
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression simplifiedBase = this.base.simplify();
        Expression simplifiedExponent = this.exponent.simplify();

        if (simplifiedBase instanceof MathValue<?> baseV && simplifiedExponent instanceof MathValue<?> exponentV) {
            Expression simplified = PowerEvaluator.applyBasicRules(baseV, exponentV);
            if (simplified != null) {
                return simplified;
            }
        }
        if (simplifiedBase instanceof PowerExpression pow) {
            if (pow.exponent instanceof MathValue<?> bEx && simplifiedExponent instanceof MathValue<?> ex) {
                if (pow.base instanceof AlgebraContainer container) {
                    Fraction bExF = bEx.getFraction();
                    Fraction exF = ex.getFraction();
                    if (container.containsAlgebra() && bExF.getDenominator().equals(BigInteger.ONE) &&
                            exF.getNumerator().equals(BigInteger.ONE) && bExF.getNumerator().equals(exF.getDenominator())) {
                        if (exF.getDenominator().testBit(0)) {
                            return pow.base;
                        } else {
                            return AbsExpression.of(pow.base);
                        }
                    }
                }
                return of(pow.base, MultiplyExpression.of(pow.exponent, simplifiedExponent).simplify());
            }
        }
        if (simplifiedBase instanceof AbsExpression abs && simplifiedExponent instanceof IntegerValue ex &&
                ex.getValue().mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
            return PowerExpression.of(abs.getValue(), simplifiedExponent);
        }
        Expression result;
        if (simplifiedBase instanceof MathValue && simplifiedExponent instanceof MathValue) {
            result = PowerEvaluator.evaluate(Context.create(), simplifiedBase, simplifiedExponent);
        } else {
            result = of(simplifiedBase, simplifiedExponent);
        }
        if (result instanceof PowerExpression power) {
            return simplify(power);
        } else {
            return result;
        }
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return ReciprocalExpression.of(this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return SignEvaluator.power(this.base, this.exponent);
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    public boolean containsAlgebra() {
        return this.base instanceof AlgebraContainer || this.exponent instanceof AlgebraContainer;
    }

    @NotNull
    public static Expression simplify(@NotNull PowerExpression power) {
        if (!(power.getExponent() instanceof RationalValue exponent)) {
            return power;
        }

        if (power.getBase() instanceof MathValue<?> base) {
            Fraction ex = exponent.getFraction();
            BigInteger m = ex.getNumerator();
            int n = ex.getDenominator().intValueExact();
            FractionRootReduction reduction = reduceRoot(base.getFraction(), n);
            if (reduction.outside.isOne()) {
                return power;
            }
            if (reduction.inside.isOne()) {
                return MathValue.wrap(reduction.outside.power(m));
            } else {
                Expression outside = MathValue.wrap(reduction.outside.power(m));
                Expression inside = PowerExpression.of(MathValue.wrap(reduction.inside), exponent);

                return MultiplyExpression.of(outside, inside);
            }
        } else {
            return power;
        }
    }

    @NotNull
    public static FractionRootReduction reduceRoot(@NotNull Fraction fraction, int root) {
        RootReduction numerator = reduceRoot(fraction.getNumerator(), root);
        RootReduction denominator = reduceRoot(fraction.getDenominator(), root);

        Fraction outside = Fraction.of(numerator.outside(), denominator.outside());
        Fraction inside = Fraction.of(numerator.inside(), denominator.inside());

        return new FractionRootReduction(outside, inside);
    }

    @NotNull
    public static RootReduction reduceRoot(@NotNull BigInteger value, int root) {
        if (root <= 1) {
            throw new IllegalArgumentException("Root must be >= 2");
        }

        if (value.signum() < 0) {
            if ((root & 1) == 0) {
                throw new ArithmeticException("Even root of negative number");
            }
            RootReduction reduction = reduceRoot(value.negate(), root);
            return new RootReduction(reduction.outside().negate(), reduction.inside());
        }

        if (value.equals(BigInteger.ZERO)) {
            return new RootReduction(BigInteger.ZERO, BigInteger.ONE);
        }

        BigInteger outside = BigInteger.ONE;
        BigInteger inside = value;
        BigInteger i = BigInteger.TWO;

        while (i.pow(root).compareTo(inside) <= 0) {
            BigInteger power = i.pow(root);
            while (inside.mod(power).equals(BigInteger.ZERO)) {
                outside = outside.multiply(i);
                inside = inside.divide(power);
            }
            i = i.add(BigInteger.ONE);
        }

        return new RootReduction(outside, inside);
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || getClass() != another.getClass()) {
            return false;
        }
        PowerExpression that = (PowerExpression) another;
        return Objects.equals(this.base, that.base) && Objects.equals(this.exponent, that.exponent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.base, this.exponent);
    }

    @Override
    public String toString() {
        if (this.exponent instanceof MathValue<?> value && value.isOne()) {
            return "Power[" + this.base + ']';
        }
        return "Power[" + this.base + "^" + this.exponent + ']';
    }

    public record RootReduction(@NotNull BigInteger outside, @NotNull BigInteger inside) {}

    public record FractionRootReduction(@NotNull Fraction outside, @NotNull Fraction inside) {}
}
