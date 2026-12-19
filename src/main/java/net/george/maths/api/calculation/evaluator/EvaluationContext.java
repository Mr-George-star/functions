package net.george.maths.api.calculation.evaluator;

import net.george.maths.api.Context;
import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.List;

public class EvaluationContext {
    private final Context context;
    private final List<Expression> expressions;

    EvaluationContext(Context context, List<Expression> expressions) {
        this.context = context;
        this.expressions = List.copyOf(expressions);
    }

    @NotNull
    public static EvaluationContext wrap(@NotNull Context context, @NotNull List<Expression> expressions) {
        return new EvaluationContext(context, expressions);
    }

    public Context getContext() {
        return this.context;
    }

    @UnmodifiableView
    public List<Expression> getExpressions() {
        return this.expressions;
    }
}
