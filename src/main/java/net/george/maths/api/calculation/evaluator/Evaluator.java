package net.george.maths.api.calculation.evaluator;

import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface Evaluator {
    @NotNull
    Expression evaluate(@NotNull EvaluationContext context);
}
