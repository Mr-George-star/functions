package net.george.maths.api.calculation;

import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.IndependentVariable;
import net.george.maths.api.basic.range.DiscreteRange;
import net.george.maths.api.calculation.evaluator.BinaryEvaluator;
import net.george.maths.api.calculation.evaluator.Evaluators;
import net.george.maths.api.value.symbol.AbstractSymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Function;

public class SummationExpression extends IteratedOperationExpression<AddExpression, BinaryEvaluator<AddExpression>> {
    private SummationExpression(@NotNull IndependentVariable variable,
                                @NotNull DiscreteRange.Created range,
                                @NotNull Function<AbstractSymbolValue, Expression> expressionFactory) {
        super(variable, range, expressionFactory);
    }

    @NotNull
    public static SummationExpression of(
            @NotNull IndependentVariable variable,
            @NotNull DiscreteRange.Created range,
            @NotNull Function<AbstractSymbolValue, Expression> expressionFactory) {
        return new SummationExpression(variable, range, expressionFactory);
    }

    @Override
    @NotNull
    public BinaryEvaluator<AddExpression> getEvaluator() {
        return Evaluators.ADD;
    }

    @Override
    protected boolean isInstanceOfCalculation(@NotNull Expression expression) {
        return expression instanceof AddExpression;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        SummationExpression that = (SummationExpression) object;
        return Objects.equals(this.variable, that.variable) &&
                Objects.equals(this.range, that.range) &&
                Objects.equals(this.expression, that.expression);
    }

    @Override
    protected char getSymbol() {
        return '∑';
    }
}
