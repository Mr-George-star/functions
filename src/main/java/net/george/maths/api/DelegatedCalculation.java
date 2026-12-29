package net.george.maths.api;

import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.evaluator.EvaluationContext;
import net.george.maths.api.calculation.evaluator.Evaluator;
import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

public interface DelegatedCalculation<T extends DelegatedCalculation<T, E>, E extends Evaluator<T>> extends AlgebraicCalculation {
    @NotNull
    static Expression combine(@NotNull DelegatedCalculation<?, ?> calculation, @NotNull UnaryOperator<Expression> transformer) {
        return calculation.createContext(Context.create()).combineAsExpression(calculation.getEvaluator(), transformer);
    }

    @Override
    @NotNull
    default Expression evaluate(@NotNull Context context) {
        return this.then(context, this.getEvaluator().evaluate(this.createContext(context)));
    }

    @NotNull
    default Expression then(@NotNull Context context, @NotNull Expression evaluated) {
        return evaluated;
    }

    @NotNull
    E getEvaluator();

    @NotNull
    EvaluationContext createContext(@NotNull Context context);
}
