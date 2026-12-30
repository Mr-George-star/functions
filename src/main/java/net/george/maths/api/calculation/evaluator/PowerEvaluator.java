package net.george.maths.api.calculation.evaluator;

import com.google.common.base.Preconditions;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.utils.Fraction;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.RationalValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.function.UnaryOperator;

@NonExtendable
public class PowerEvaluator implements Evaluator<PowerExpression> {
    static final PowerEvaluator INSTANCE = new PowerEvaluator();

    private PowerEvaluator() {
    }

    @NotNull
    @Override
    public Expression evaluate(@NotNull EvaluationContext context) {
        return evaluate(context.getContext(), context.getExpressions().get(0), context.getExpressions().get(1));
    }

    @NotNull
    public static Expression evaluate(@NotNull Context context, @NotNull Expression base, @NotNull Expression exponent) {
        base = base.evaluate(context);
        exponent = exponent.evaluate(context);
        if (base instanceof MathValue<?> baseV && exponent instanceof MathValue<?> exponentV) {
            Expression simplified = applyBasicRules(baseV, exponentV);
            if (simplified != null) {
                return simplified;
            }

            if (exponentV instanceof IntegerValue integer) {
                return evaluateIntegerExponent(baseV, integer);
            } else if (exponentV instanceof RationalValue rational) {
                return evaluateRationalExponent(baseV, rational);
            }
        }
        return PowerExpression.of(base, exponent);
    }

    @Nullable
    public static Expression applyBasicRules(@NotNull MathValue<?> base, @NotNull MathValue<?> exponent) {
        if (base.isZero()) {
            if (exponent.isZero()) {
                throw new ArithmeticException("0^0 is undefined");
            }
            if (exponent.getSign().isDefinitelyNegative()) {
                throw new ArithmeticException("0 is an invalid divisor");
            }
            return MathValue.ZERO;
        }
        if (base.isOne()) {
            return MathValue.ONE;
        }
        if (exponent.isZero()) {
            return MathValue.ONE;
        }
        if (exponent.isOne()) {
            return base;
        }
        return null;
    }

    @NotNull
    private static Expression evaluateIntegerExponent(@NotNull MathValue<?> base, @NotNull IntegerValue exponent) {
        checkExponent(exponent);
        return MathValue.wrap(base.getFraction().power(exponent.getValue()));
    }

    @NotNull
    private static Expression evaluateRationalExponent(@NotNull MathValue<?> base, @NotNull RationalValue exponent) {
        Fraction ex = exponent.getFraction();
        Fraction root = exactRoot(base.getFraction(), ex.getDenominator().intValueExact());
        if (root != null) {
            return MathValue.wrap(root.power(ex.getNumerator()));
        }
        return PowerExpression.of(base, exponent);
    }

    public static void checkExponent(@NotNull Expression exponent) {
        if (exponent instanceof IntegerValue integer) {
            if (integer.getValue().bitLength() > 31) {
                throw new IllegalStateException("The exponent is too big!");
            }
        }
    }

    @Nullable
    private static Fraction exactRoot(@NotNull Fraction value, int exponent) {
        if (exponent <= 0) {
            throw new IllegalArgumentException("Root exponent must be positive");
        }
        BigInteger n = exactRoot(value.getNumerator(), exponent);
        BigInteger d = exactRoot(value.getDenominator(), exponent);
        if (n == null || d == null) {
            return null;
        } else {
            return Fraction.of(n, d);
        }
    }

    @Override
    @NotNull
    public PowerExpression combine(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer) {
        Preconditions.checkState(context.getExpressions().size() == 2, "There must be exactly two expressions");
        Preconditions.checkState(context.getExpressions().get(1).getSign().isNonNegative(), "The exponent must be non-negative");
        return (PowerExpression) PowerExpression.of(context.getExpressions().get(0), context.getExpressions().get(1));
    }

    @Nullable
    private static BigInteger exactRoot(@NotNull BigInteger value, int exponent) {
        if (value.signum() < 0) {
            if ((exponent & 1) == 0) {
                return null;
            }
            BigInteger root = exactRoot(value.negate(), exponent);
            return root == null ? null : root.negate();
        }

        if (value.equals(BigInteger.ZERO) || value.equals(BigInteger.ONE)) {
            return value;
        }

        BigInteger low = BigInteger.ZERO;
        BigInteger high = BigInteger.ONE.shiftLeft((value.bitLength() + exponent - 1) / exponent);

        while (low.compareTo(high) <= 0) {
            BigInteger mid = low.add(high).shiftRight(1);
            BigInteger power = mid.pow(exponent);

            int cmp = power.compareTo(value);
            if (cmp == 0) {
                return mid;
            }
            if (cmp < 0) {
                low = mid.add(BigInteger.ONE);
            } else {
                high = mid.subtract(BigInteger.ONE);
            }
        }
        return null;
    }

    /* util */

    @NotNull
    public static BigDecimal rationalPow(@NotNull BigDecimal base, @NotNull Fraction exponent, int scale, @NotNull RoundingMode mode) {
        return rationalPow(base, exponent, scale, mode, scale + 20);
    }

    @NotNull
    public static BigDecimal rationalPow(@NotNull BigDecimal base, @NotNull Fraction exponent, int scale, @NotNull RoundingMode mode, int precision) {
        if (base.signum() == 0) {
            if (exponent.getNumerator().signum() < 0) {
                throw new ArithmeticException("Zero to negative power");
            }
            return BigDecimal.ZERO.setScale(scale, mode);
        }
        int m = exponent.getNumerator().abs().intValueExact();
        int n = exponent.getDenominator().intValueExact();
        boolean negativeExponent = exponent.getNumerator().signum() < 0;
        boolean negativeBase = base.signum() < 0;
        if (negativeBase && (n & 1) == 0) {
            throw new ArithmeticException("Negative base with even denominator");
        }
        int sign = 1;
        if (negativeBase) {
            base = base.abs();
            if ((m & 1) == 1) {
                sign = -1;
            }
        }

        MathContext context = new MathContext(precision, mode);
        BigDecimal A = base.pow(m, context);
        BigDecimal x;

        try {
            double guess = Math.pow(base.doubleValue(), ((double) m) / n);

            if (Double.isFinite(guess) && guess > 0) {
                x = BigDecimal.valueOf(guess);
            } else {
                x = base.max(BigDecimal.ONE);
            }
        } catch (Exception exception) {
            x = base.max(BigDecimal.ONE);
        }

        BigDecimal tol = BigDecimal.ONE.scaleByPowerOfTen(-scale);
        BigDecimal bdN = BigDecimal.valueOf(n);
        BigDecimal bdNMinus1 = BigDecimal.valueOf(n - 1L);

        for (int i = 0; i < 100; i++) {
            BigDecimal prev = x;
            BigDecimal xPow = x.pow(n - 1, context);
            BigDecimal part = A.divide(xPow, context);

            x = x.multiply(bdNMinus1, context).add(part, context).divide(bdN, context);

            BigDecimal difference = x.subtract(prev).abs();
            BigDecimal threshold = tol.multiply(x.abs().max(BigDecimal.ONE));

            if (difference.compareTo(threshold) <= 0) {
                break;
            }
        }

        if (negativeExponent) {
            x = BigDecimal.ONE.divide(x, context);
        }
        x = x.setScale(scale, mode);

        if (sign < 0) {
            x = x.negate();
        }
        return x;
    }
}
