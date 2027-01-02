package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.*;
import net.george.maths.api.*;
import net.george.maths.api.basic.Monomial;
import net.george.maths.api.basic.MonomialExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.evaluator.*;
import net.george.maths.api.calculation.operator.Operators;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.sign.SignEvaluator;
import net.george.maths.api.utils.ExpressionComparator;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.utils.SimplificationUtils;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public final class AddExpression implements DelegatedCalculation<AddExpression, BinaryEvaluator<AddExpression>> {
    private final ObjectImmutableList<Expression> terms;

    private AddExpression(@NotNull List<Expression> terms) {
        if (terms.size() <= 1) {
            throw new IllegalArgumentException("The size of terms should be bigger than 1");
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

    @Override
    @NotNull
    public BinaryEvaluator<AddExpression> getEvaluator() {
        return Evaluators.ADD;
    }

    @Override
    @NotNull
    public EvaluationContext createContext(@NotNull Context context) {
        return EvaluationContext.wrap(context, this.terms);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression combined = DelegatedCalculation.combine(this, Expression::simplify);
        if (combined.isZero()) {
            return MathValue.ZERO;
        }
        if (!(combined instanceof AddExpression)) {
            return combined;
        }
        MathValue<?> constant = MathValue.ZERO;
        Object2ObjectOpenHashMap<ObjectSet<PowerPair>, MathValue<?>> grouped = new Object2ObjectOpenHashMap<>();
        List<Expression> unresolvable = new ArrayList<>();
        for (Expression term : ((AddExpression) combined).terms) {
            if (term instanceof MathValue<?> value) {
                constant = Operators.add(constant, value);
            } else if (term instanceof Monomial monomial) {
                monomial.ifMonomialized(resolved ->
                        grouped.merge(resolved.getPowers().orElseThrow(), resolved.getCoefficient().orElseThrow(), Operators::add),
                        unresolved -> unresolvable.add(term)
                );
            } else {
                unresolvable.add(term);
            }
        }
        List<Expression> monomials = new ArrayList<>();
        grouped.forEach((powers, coefficient) -> {
            if (!coefficient.isZero()) {
                monomials.add(MonomialExpression.of(coefficient, powers.toArray(PowerPair[]::new)));
            }
        });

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
    public Expression expand() {
        ObjectArrayList<Expression> terms = new ObjectArrayList<>();
        for (Expression term : this.terms) {
            terms.add(term.expand());
        }
        if (terms.isEmpty()) {
            return MathValue.ZERO;
        }
        if (terms.size() == 1) {
            return terms.get(0);
        }
        return DelegatedCalculation.combine(AddExpression.of(terms.toArray(Expression[]::new)), UnaryOperator.identity());
    }

    @Override
    public boolean isConstant() {
        return this.terms.stream().allMatch(Expression::isConstant);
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
    @NotNull
    public Expression getDenominatorProduct() {
        return MultiplyExpression.of(
                this.terms.stream().map(Expression::getDenominatorProduct).collect(Collectors.toCollection(ObjectArrayList::of))
        ).evaluate(Context.create());
    }

    @Override
    public boolean containsAlgebra() {
        return this.terms.stream().anyMatch(VariableExpression::containsAlgebra);
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        return this.terms.stream()
                .filter(VariableExpression.class::isInstance)
                .map(VariableExpression.class::cast)
                .map(VariableExpression::getHighestDegree)
                .reduce(OptionalInt.of(0), (a, b) ->
                        a.isPresent() && b.isPresent()
                                ? OptionalInt.of(Math.max(a.getAsInt(), b.getAsInt()))
                                : OptionalInt.empty()
                );
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        return new ObjectOpenHashSet<>(this.terms.stream()
                .filter(VariableExpression.class::isInstance)
                .map(VariableExpression.class::cast)
                .map(VariableExpression::getVariables)
                .flatMap(Collection::stream)
                .toArray(SymbolValue[]::new));
    }

    @UnmodifiableView
    @NotNull
    public List<Expression> getTerms() {
        return Collections.unmodifiableList(this.terms);
    }

    @Override
    @NotNull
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
        int hash = 0;
        for (Expression term : this.terms) {
            hash += Integer.rotateLeft(term.hashCode(), 16);
        }
        return hash;
    }
}
