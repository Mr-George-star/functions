package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.*;
import net.george.maths.api.*;
import net.george.maths.api.basic.MonomialExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.calculation.evaluator.*;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.sign.SignEvaluator;
import net.george.maths.api.utils.ExpressionComparator;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;

public class AddExpression implements DelegatedCalculation {
    private final ObjectImmutableList<Expression> terms;

    private AddExpression(@NotNull List<Expression> terms) {
        if (terms.size() <= 1) {
            throw new IllegalArgumentException("The size of terms should be bigger than 1.");
        }
        this.terms = new ObjectImmutableList<>(terms);
    }

    @NotNull
    public static AddExpression of(@NotNull Expression term, @NotNull Expression... others) {
        return of(SimplificationUtils.mergeExpressions(term, others));
    }

    @NotNull
    public static AddExpression of(@NotNull Expression[] terms) {
        return of(Arrays.stream(terms).toList());
    }

    @NotNull
    public static AddExpression of(@NotNull List<Expression> terms) {
        return new AddExpression(terms);
    }

    @NotNull
    public static AddExpression subtract(@NotNull Expression term, @NotNull Expression... others) {
        return of(SimplificationUtils.mergeExpressions(term, Arrays.stream(others).map(Expression::negate).toArray(Expression[]::new)));
    }

    @NotNull
    @Override
    public Evaluator getEvaluator() {
        return Evaluators.ADD;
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
                continue;
            }
            if (simplified instanceof AddExpression addition) {
                simplifiedTerms.addAll(addition.terms);
                continue;
            }
            simplifiedTerms.add(simplified);
        }
        if (simplifiedTerms.isEmpty()) {
            return MathValue.ZERO;
        }

        if (simplifiedTerms.size() == 1) {
            return simplifiedTerms.get(0);
        }

        /* final simplification */
        MathValue<?> constant = MathValue.ZERO;
        Object2ObjectOpenHashMap<Map<SymbolValue, Integer>, MathValue<?>> grouped = new Object2ObjectOpenHashMap<>();
        List<Expression> unresolvable = new ArrayList<>();
        for (Expression term : simplifiedTerms) {
            if (term instanceof MathValue<?> value) {
                constant = Operators.add(List.of(constant, value));
            } else if (term instanceof MonomialExpression monomial) {
                grouped.merge(monomial.getPowers(), monomial.getCoefficient(), Operators::add);
            } else if (term instanceof SymbolValue symbol) {
                grouped.merge(symbol.toPowerMap(), MathValue.ONE, Operators::add);
            } else {
                unresolvable.add(term);
            }
        }
        List<Expression> monomials = new ArrayList<>();
        grouped.forEach((powers, coefficient) ->
                monomials.add(MonomialExpression.of(coefficient, powers))
        );

        List<Expression> finalTerms = new ArrayList<>();
        if (!constant.isZero()) {
            finalTerms.add(constant);
        }
        finalTerms.addAll(monomials);
        finalTerms.addAll(unresolvable);
        if (finalTerms.isEmpty()) {
            return MathValue.ZERO;
        }
        if (finalTerms.size() == 1) {
            return finalTerms.get(0);
        }
        finalTerms.sort(ExpressionComparator.INSTANCE);
        return of(finalTerms);
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return ReciprocalExpression.of(this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        Sign result = Sign.ZERO;

        for (Expression term : this.terms) {
            Sign sign = term.getSign();
            if (sign == Sign.UNKNOWN) {
                return Sign.UNKNOWN;
            }
            result = SignEvaluator.add(result, sign);
        }

        return result;
    }

    @Override
    @NotNull
    public Expression negate() {
        return AddExpression.of(this.terms.stream().map(Expression::negate).toArray(Expression[]::new));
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
        return Operators.debugString("Add", this.terms);
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || this.getClass() != another.getClass()) {
            return false;
        }
        AddExpression that = (AddExpression) another;
        return Objects.equals(this.terms, that.terms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.terms);
    }
}
