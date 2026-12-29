package net.george.maths.api.calculation.evaluator;

import net.george.maths.api.AlgebraicCalculation;
import net.george.maths.api.Context;
import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.List;
import java.util.function.UnaryOperator;

public final class EvaluationContext {
    private final Context context;
    private final List<Expression> expressions;

    EvaluationContext(@NotNull Context context, @NotNull List<Expression> expressions) {
        this.context = context;
        this.expressions = List.copyOf(expressions);
    }

    @NotNull
    public static EvaluationContext wrap(@NotNull Context context, @NotNull List<Expression> expressions) {
        return new EvaluationContext(context, expressions);
    }

    @NotNull
    public Context getContext() {
        return this.context;
    }

    @UnmodifiableView
    @NotNull
    public List<Expression> getExpressions() {
        return this.expressions;
    }

    @NotNull
    public <T extends AlgebraicCalculation> T combine(@NotNull Evaluator<T> evaluator, @NotNull UnaryOperator<Expression> transformer) {
        return evaluator.combine(this, transformer);
    }

    @NotNull
    public Expression combineAsExpression(@NotNull Evaluator<?> evaluator, @NotNull UnaryOperator<Expression> transformer) {
        return evaluator.combineAsExpression(this, transformer);
    }
}
