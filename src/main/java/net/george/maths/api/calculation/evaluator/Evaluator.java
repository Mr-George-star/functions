package net.george.maths.api.calculation.evaluator;

import net.george.maths.api.AlgebraicCalculation;
import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

public interface Evaluator<T extends AlgebraicCalculation> {
    @NotNull
    Expression evaluate(@NotNull EvaluationContext context);

    @NotNull
    T combine(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer);

    @NotNull
    default Expression combineAsExpression(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer) {
        return this.combine(context, transformer);
    }
}
