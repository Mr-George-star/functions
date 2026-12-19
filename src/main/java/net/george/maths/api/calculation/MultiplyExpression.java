package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import net.george.maths.api.*;
import net.george.maths.api.basic.MonomialExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.calculation.evaluator.*;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.sign.SignEvaluator;
import net.george.maths.api.utils.ExpressionComparator;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;

public class MultiplyExpression implements DelegatedCalculation {
    private final ObjectImmutableList<Expression> terms;

    private MultiplyExpression(@NotNull List<Expression> terms) {
        if (terms.size() <= 1) {
            throw new IllegalArgumentException("The size of terms should be bigger than 1");
        }
        this.terms = new ObjectImmutableList<>(terms);
    }

    @NotNull
    public static MultiplyExpression of(@NotNull Expression term, @NotNull Expression... others) {
        return of(SimplificationUtils.mergeExpressions(term, others));
    }

    @NotNull
    public static MultiplyExpression of(@NotNull Expression[] terms) {
        return of(Arrays.stream(terms).toList());
    }

    @NotNull
    public static MultiplyExpression of(@NotNull List<Expression> terms) {
        return new MultiplyExpression(terms);
    }

    @NotNull
    @Override
    public Evaluator getEvaluator() {
        return Evaluators.MULTIPLY;
    }

    @NotNull
    @Override
    public EvaluationContext createContext(@NotNull Context context) {
        return EvaluationContext.wrap(context, this.terms);
    }

    @Override
    @NotNull
    public Expression simplify() {
        ObjectArrayList<Expression> simplifiedTerms = new ObjectArrayList<>();
        for (Expression term : this.terms) {
            Expression simplified = term.simplify();
            if (simplified.isZero()) {
                return MathValue.ZERO;
            }
            if (SimplificationUtils.isOne(simplified)) {
                continue;
            }
            if (simplified instanceof MultiplyExpression multiplication) {
                simplifiedTerms.addAll(multiplication.terms);
                continue;
            }
            simplifiedTerms.add(simplified);
        }

        if (simplifiedTerms.isEmpty()) {
            return MathValue.ONE;
        }
        if (simplifiedTerms.size() == 1) {
            return simplifiedTerms.get(0);
        }

        /* final simplification */

        MathValue<?> coefficient = MathValue.ONE;
        Object2ObjectOpenHashMap<SymbolValue, Integer> powers = new Object2ObjectOpenHashMap<>();
        Object2ObjectOpenHashMap<ArithmeticExpression, ReciprocalExpression> reciprocals = new Object2ObjectOpenHashMap<>();
        List<Expression> unresolvable = new ArrayList<>();
        for (Expression term : simplifiedTerms) {
            if (term instanceof ReciprocalExpression reciprocal) {
                reciprocals.put(reciprocal.getOperand(), reciprocal);
                continue;
            }
            if (reciprocals.containsKey(term)) {
                reciprocals.remove(term);
                continue;
            }
            if (term instanceof MathValue<?> value) {
                coefficient = Operators.multiply(coefficient, value);
            } else if (term instanceof SymbolValue symbol) {
                powers.merge(symbol, 1, Integer::sum);
            } else if (term instanceof AddExpression addition) {
                if (addition.containsAlgebra()) {
                    unresolvable.add(addition);
                } else {
                    coefficient = Operators.multiply(coefficient, addition.evaluate(Context.create()));
                }
            } else if (term instanceof PowerExpression power) {
                if (power.getExponent() instanceof IntegerValue integer) {
                    PowerEvaluator.checkExponent(integer);
                    if (power.getBase() instanceof SymbolValue symbol) {
                        powers.merge(symbol, integer.getValue().intValueExact(), Integer::sum);
                    } else if (power.getBase() instanceof MathValue) {
                        coefficient = Operators.multiply(coefficient, power);
                    } else {
                        unresolvable.add(power);
                    }
                } else {
                    unresolvable.add(power);
                }
            } else if (term instanceof MonomialExpression monomial) {
                coefficient = Operators.multiply(coefficient, monomial.getCoefficient());
                monomial.getPowers().forEach((symbol, integer) -> powers.merge(symbol, integer, Integer::sum));
            } else {
                unresolvable.add(term);
            }
        }

        unresolvable.addAll(reciprocals.values());
        if (unresolvable.isEmpty()) {
            return MonomialExpression.of(coefficient, powers);
        } else {
            List<Expression> result = new ArrayList<>(unresolvable);
            result.add(MonomialExpression.of(coefficient, powers));
            result.sort(ExpressionComparator.INSTANCE);
            return MultiplyExpression.of(result);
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
        Sign result = Sign.POSITIVE;

        for (Expression term : this.terms) {
            Sign sign = term.getSign();
            if (sign == Sign.ZERO) {
                return Sign.ZERO;
            }
            if (sign == Sign.UNKNOWN) {
                return Sign.UNKNOWN;
            }
            result = SignEvaluator.multiply(result, sign);
        }

        return result;
    }

    @Override
    @NotNull
    public Expression negate() {
        List<Expression> copied = new ArrayList<>(this.terms);
        if (copied.get(0) instanceof MathValue<?> value) {
            copied.set(0, value.negate());
            return MultiplyExpression.of(copied);
        }
        List<Expression> result = new ArrayList<>();
        result.add(MathValue.NEGATIVE_ONE);
        result.addAll(copied);
        return MultiplyExpression.of(result);
    }

    @Override
    public boolean containsAlgebra() {
        return this.terms.stream().anyMatch(AlgebraContainer::isOf);
    }

    @UnmodifiableView
    @NotNull
    public List<Expression> getTerms() {
        return Collections.unmodifiableList(this.terms);
    }

    @Override
    public String toString() {
        return Operators.debugString("Multiply", this.terms);
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        MultiplyExpression that = (MultiplyExpression) another;
        return Objects.equals(this.terms, that.terms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.terms);
    }
}
