package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.DelegatedCalculation;
import net.george.maths.api.VariableExpression;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.IndependentVariable;
import net.george.maths.api.basic.range.DiscreteRange;
import net.george.maths.api.calculation.evaluator.EvaluationContext;
import net.george.maths.api.calculation.evaluator.Evaluator;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.AbstractSymbolValue;
import net.george.maths.api.value.symbol.SetSymbolValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public abstract class IteratedOperationExpression<T extends DelegatedCalculation<T, E>, E extends Evaluator<T>> implements
        DelegatedCalculation<T, E> {
    protected final IndependentVariable variable;
    protected final DiscreteRange.Created range;
    protected final Expression expression;
    protected final SetSymbolValue.Factory<IntegerValue> symbolFactory;
    protected final BiFunction<SetSymbolValue<IntegerValue>, Context, Expression> evaluation;

    protected IteratedOperationExpression(@NotNull IndependentVariable variable,
                                @NotNull DiscreteRange.Created range,
                                @NotNull Function<AbstractSymbolValue, Expression> expressionFactory) {
        this.variable = variable;
        this.range = range;
        this.expression = expressionFactory.apply(variable.toSymbol());
        this.symbolFactory = SetSymbolValue.ofFactory(variable.toSymbol());
        this.evaluation = (value, context) -> expressionFactory.apply(value).evaluate(context);
    }

    @NotNull
    @Override
    public abstract E getEvaluator();

    protected abstract boolean isInstanceOfCalculation(@NotNull Expression expression);

    @NotNull
    @Override
    public EvaluationContext createContext(@NotNull Context context) {
        DiscreteRange.Evaluated evaluatedRange = this.range.evaluate(context);
        List<Expression> evaluated = new ArrayList<>();
        for (int value : evaluatedRange) {
            evaluated.add(this.evaluation.apply(this.symbolFactory.build(IntegerValue.of(value)), context));
        }
        return EvaluationContext.wrap(Context.create(), evaluated);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression combined = DelegatedCalculation.combine(this, UnaryOperator.identity());
        if (this.isInstanceOfCalculation(combined)) {
            return combined.simplify();
        } else {
            return combined;
        }
    }

    @Override
    @NotNull
    public Expression expand() {
        Expression combined = DelegatedCalculation.combine(this, UnaryOperator.identity());
        if (this.isInstanceOfCalculation(combined)) {
            return combined.expand();
        } else {
            return combined;
        }
    }

    @Override
    public boolean isConstant() {
        return this.expression.isConstant();
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.UNKNOWN;
    }

    @Override
    public boolean containsAlgebra() {
        if (this.expression instanceof VariableExpression variableExpression) {
            return variableExpression.containsAlgebra();
        }
        return false;
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        if (this.expression instanceof VariableExpression variableExpression) {
            return variableExpression.getHighestDegree();
        }
        return OptionalInt.of(0);
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        if (this.expression instanceof VariableExpression variableExpression) {
            return variableExpression.getVariables();
        }
        return ObjectSets.emptySet();
    }

    @Override
    public abstract boolean equals(Object object);

    @Override
    public int hashCode() {
        return Objects.hash(this.variable, this.range, this.expression);
    }

    protected abstract char getSymbol();

    @Override
    @NotNull
    public String toString() {
        return this.getSymbol() + "(" +
                this.variable +
                "=" +
                this.range.getInitial() +
                ", " + this.range.getMax() +
                ") " +
                this.expression;
    }
}
