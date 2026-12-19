package net.george.maths.api.calculation.evaluator;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.Operators;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public enum Evaluators implements Evaluator {
    ADD(context -> {
        List<Expression> evaluated = context.getExpressions().stream()
                .map(expression -> expression.evaluate(context.getContext())).toList();
        ObjectArrayList<Expression> expressions = new ObjectArrayList<>();
        for (Expression expression : evaluated) {
            Expression negated = expression.negate();
            if (expressions.contains(negated)) {
                expressions.remove(negated);
            } else {
                expressions.add(expression);
            }
        }
        for (Expression expression : expressions) {
            if (!(expression instanceof MathValue)) {
                return AddExpression.of(expressions.toArray(Expression[]::new));
            }
        }
        return Operators.add(expressions);
    }),
    MULTIPLY(context -> {
        List<Expression> evaluated = context.getExpressions().stream()
                .map(expression -> expression.evaluate(context.getContext())).toList();
        for (Expression expression : evaluated) {
            if (!(expression instanceof MathValue)) {
                return MultiplyExpression.of(evaluated.toArray(Expression[]::new));
            }
        }
        return Operators.multiply(evaluated);
    }),
    POWER(PowerEvaluator.INSTANCE);

    private final Evaluator evaluator;

    Evaluators(Evaluator evaluator) {
        this.evaluator = evaluator;
    }

    @NotNull
    @Override
    public Expression evaluate(@NotNull EvaluationContext context) {
        return this.evaluator.evaluate(context);
    }
}
