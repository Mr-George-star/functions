package net.george.maths.api;

import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.evaluator.EvaluationContext;
import net.george.maths.api.calculation.evaluator.Evaluator;
import org.jetbrains.annotations.NotNull;

public interface DelegatedCalculation extends AlgebraicCalculation {
    @NotNull
    @Override
    default Expression evaluate(@NotNull Context context) {
        return this.then(context, this.getEvaluator().evaluate(this.createContext(context)));
    }

    @NotNull
    default Expression then(@NotNull Context context, @NotNull Expression evaluated) {
        return evaluated;
    }

    @NotNull
    Evaluator getEvaluator();

    @NotNull
    EvaluationContext createContext(@NotNull Context context);
}
