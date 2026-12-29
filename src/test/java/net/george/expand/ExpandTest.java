package net.george.expand;

import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.IndependentVariable;
import net.george.maths.api.basic.range.DiscreteRange;
import net.george.maths.api.calculation.*;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.symbol.AbstractSymbolValue;

import java.util.ArrayList;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

abstract class ExpandTest {
    protected static MathValue<?> n(long value) {
        return MathValue.wrap(value);
    }

    protected static Expression add(Expression... terms) {
        ArrayList<Expression> valid = new ArrayList<>();
        for (Expression term : terms) {
            if (!term.isZero()) {
                valid.add(term);
            }
        }
        return switch (valid.size()) {
            case 0 -> MathValue.ZERO;
            case 1 -> valid.get(0);
            default -> AddExpression.of(valid);
        };
    }

    protected static Expression multiply(Expression... factors) {
        ArrayList<Expression> valid = new ArrayList<>();
        for (Expression factor : factors) {
            if (factor.isZero()) {
                return MathValue.ZERO;
            }
            if (!SimplificationUtils.isOne(factor)) {
                valid.add(factor);
            }
        }
        return switch (valid.size()) {
            case 0 -> MathValue.ONE;
            case 1 -> valid.get(0);
            default -> MultiplyExpression.of(valid);
        };
    }

    protected static PowerExpression power(Expression base, long exponent) {
        return PowerExpression.of(base, n(exponent));
    }

    protected static SummationExpression sigma(int initial, int max, int step, Function<AbstractSymbolValue, Expression> factory) {
        return SummationExpression.of(IndependentVariable.I, DiscreteRange.of(initial, max, step), factory);
    }

    protected static ProductExpression product(int initial, int max, int step, Function<AbstractSymbolValue, Expression> factory) {
        return ProductExpression.of(IndependentVariable.I, DiscreteRange.of(initial, max, step), factory);
    }

    protected static void assertExpanded(Expression expected, Expression actual) {
        assertEquals(expected.simplify(), actual.expand().simplify());
    }

    protected static void assertIdempotent(Expression expression) {
        Expression once = expression.expand();
        assertEquals(once.simplify(), once.expand().simplify());
    }
}
