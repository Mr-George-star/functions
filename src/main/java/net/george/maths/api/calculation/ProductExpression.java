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

public class ProductExpression extends IteratedOperationExpression<MultiplyExpression, BinaryEvaluator<MultiplyExpression>> {
    private ProductExpression(@NotNull IndependentVariable variable,
                              @NotNull DiscreteRange.Created range,
                              @NotNull Function<AbstractSymbolValue, Expression> expressionFactory) {
        super(variable, range, expressionFactory);
    }

    @NotNull
    public static ProductExpression of(
            @NotNull IndependentVariable variable,
            @NotNull DiscreteRange.Created range,
            @NotNull Function<AbstractSymbolValue, Expression> expressionFactory) {
        return new ProductExpression(variable, range, expressionFactory);
    }

    @Override
    @NotNull
    public BinaryEvaluator<MultiplyExpression> getEvaluator() {
        return Evaluators.MULTIPLY;
    }

    @Override
    protected boolean isInstanceOfCalculation(@NotNull Expression expression) {
        return expression instanceof MultiplyExpression;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        ProductExpression that = (ProductExpression) object;
        return Objects.equals(this.variable, that.variable) &&
                Objects.equals(this.range, that.range) &&
                Objects.equals(this.expression, that.expression);
    }

    @Override
    protected char getSymbol() {
        return '∏';
    }
}
