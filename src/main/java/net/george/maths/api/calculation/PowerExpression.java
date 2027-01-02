package net.george.maths.api.calculation;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.*;
import net.george.maths.api.basic.*;
import net.george.maths.api.calculation.evaluator.EvaluationContext;
import net.george.maths.api.calculation.evaluator.Evaluator;
import net.george.maths.api.calculation.evaluator.Evaluators;
import net.george.maths.api.calculation.evaluator.PowerEvaluator;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.sign.SignEvaluator;
import net.george.maths.api.utils.Fraction;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.RationalValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicReference;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class PowerExpression implements DelegatedCalculation<PowerExpression, Evaluator<PowerExpression>>, Monomial {
    private final Expression base;
    private final Expression exponent;
    private final Optional<MathValue<?>> coefficient;
    private final Optional<ObjectSet<PowerPair>> powerSet;

    private PowerExpression(@NotNull Expression base, @NotNull Expression exponent) {
        this.base = base;
        this.exponent = exponent;

        if (exponent instanceof IntegerValue integer) {
            PowerEvaluator.checkExponent(integer);
            if (integer.isZero()) {
                if (base.isZero()) {
                    throw new ArithmeticException("0^0 is undefined");
                }
                this.coefficient = Optional.of(MathValue.ONE);
                this.powerSet = Optional.of(ObjectSets.emptySet());
            } else if (integer.getSign().isDefinitelyNegative()) {
                this.coefficient = Optional.empty();
                this.powerSet = Optional.empty();
            } else if (base instanceof MathValue<?> value) {
                Expression result = PowerEvaluator.evaluate(Context.create(), value, integer);
                Preconditions.checkState(result instanceof MathValue<?>, "The result must be a MathValue");
                this.coefficient = Optional.of((MathValue<?>) result);
                this.powerSet = Optional.of(ObjectSets.emptySet());
            } else if (base instanceof SymbolValue symbol) {
                this.coefficient = Optional.of(MathValue.ONE);
                this.powerSet = Optional.of(ObjectSets.singleton(PowerPair.of(symbol, integer.getValue().intValueExact())));
            } else if (base instanceof MultiplyExpression multiply) {
                Expression simplified = multiply.simplify();
                if (simplified instanceof MathValue<?> value) {
                    Expression result = PowerEvaluator.evaluate(Context.create(), value, integer);
                    Preconditions.checkState(result instanceof MathValue<?>, "The result must be a MathValue");
                    this.coefficient = Optional.of((MathValue<?>) result);
                    this.powerSet = Optional.of(ObjectSets.emptySet());
                } else if (simplified instanceof Monomial monomial) {
                    AtomicReference<Optional<MathValue<?>>> finalCoefficient = new AtomicReference<>(Optional.empty());
                    AtomicReference<Optional<ObjectSet<PowerPair>>> finalPowerSet = new AtomicReference<>(Optional.empty());
                    monomial.ifMonomialized(resolved -> {
                        Expression coefficient = PowerEvaluator.evaluate(Context.create(), resolved.getCoefficient().orElseThrow(), integer);
                        Preconditions.checkState(coefficient instanceof MathValue<?>, "The coefficient must be a MathValue");

                        int intExponent = integer.getValue().intValueExact();
                        ObjectSet<PowerPair> powers = new ObjectOpenHashSet<>();
                        for (PowerPair pair : resolved.getPowers().orElseThrow()) {
                            powers.add(PowerPair.of(pair.getBase(), Math.multiplyExact(pair.getExponent(), intExponent)));
                        }
                        finalCoefficient.set(Optional.of((MathValue<?>) coefficient));
                        finalPowerSet.set(Optional.of(powers));
                    }, unresolved -> {});
                    this.coefficient = finalCoefficient.get();
                    this.powerSet = finalPowerSet.get();
                } else {
                    this.coefficient = Optional.empty();
                    this.powerSet = Optional.empty();
                }
            } else {
                this.coefficient = Optional.empty();
                this.powerSet = Optional.empty();
            }
        } else {
            this.coefficient = Optional.empty();
            this.powerSet = Optional.empty();
        }
    }

    @NotNull
    public static Expression of(@NotNull Expression base, @NotNull Expression exponent) {
        if (exponent.getSign().isDefinitelyNegative()) {
            PowerEvaluator.checkExponent(exponent);
            return FractionExpression.reciprocal(of(base, exponent.negate().evaluate(Context.create())));
        }
        if (SimplificationUtils.isOne(exponent.simplify())) {
            return base;
        }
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

    @Override
    @NotNull
    public Expression then(@NotNull Context context, @NotNull Expression evaluated) {
        if (evaluated instanceof PowerExpression power) {
            return simplify(power);
        } else {
            return evaluated;
        }
    }

    @Override
    @NotNull
    public Evaluator<PowerExpression> getEvaluator() {
        return Evaluators.POWER;
    }

    @Override
    @NotNull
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
                if (pow.base instanceof VariableExpression expression) {
                    Fraction bExF = bEx.getFraction();
                    Fraction exF = ex.getFraction();
                    if (expression.containsAlgebra() && bExF.getDenominator().equals(BigInteger.ONE) &&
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
    public Expression expand() {
        Expression simplifiedBase = this.base.expand().simplify();
        Expression simplifiedExponent = this.exponent.expand().simplify();
        if (simplifiedExponent instanceof IntegerValue integer && integer.getSign().isDefinitelyPositive()) {
            PowerEvaluator.checkExponent(integer);
            Expression result = MathValue.ONE;
            for (int i = 0; i < integer.getValue().intValueExact(); i++) {
                result = MultiplyExpression.of(result, simplifiedBase).expand();
            }
            return result.simplify();
        } else if (simplifiedExponent.isZero()) {
            if (simplifiedBase.isZero()) {
                throw new ArithmeticException("0^0 is undefined");
            }
            return MathValue.ONE;
        } else {
            return this;
        }
    }

    @Override
    public boolean isConstant() {
        return this.base.isConstant() && this.exponent.isConstant();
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
        return this.base instanceof VariableExpression || this.exponent instanceof VariableExpression;
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        if (this.exponent instanceof IntegerValue integer) {
            return OptionalInt.of(integer.getValue().intValue());
        } else {
            return OptionalInt.empty();
        }
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        if (this.base instanceof VariableExpression variableExpression) {
            return variableExpression.getVariables();
        } else {
            return ObjectSets.emptySet();
        }
    }

    @Override
    @NotNull
    public Optional<MathValue<?>> getCoefficient() {
        return this.coefficient;
    }

    @Override
    @NotNull
    public Optional<ObjectSet<PowerPair>> getPowers() {
        return this.powerSet;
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
    @NotNull
    public String toString() {
        if (this.exponent instanceof MathValue<?> value && value.isOne()) {
            return "Power[" + this.base + ']';
        }
        return "Power[" + this.base + "^" + this.exponent + ']';
    }

    public record RootReduction(@NotNull BigInteger outside, @NotNull BigInteger inside) {}

    public record FractionRootReduction(@NotNull Fraction outside, @NotNull Fraction inside) {}
}
