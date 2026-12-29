package net.george.maths.api.calculation.evaluator;

import com.google.common.base.Preconditions;
import net.george.maths.api.AlgebraicCalculation;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.operator.OperateFunction;
import net.george.maths.api.calculation.operator.Operators;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.UnaryOperator;

public interface BinaryEvaluator<T extends AlgebraicCalculation> extends Evaluator<T> {
    @NotNull
    OperateFunction getOperator();

    @Override
    @NotNull
    default Expression evaluate(@NotNull EvaluationContext context) {
        List<Expression> expressions = this.composeExpressions(context, expression -> expression.evaluate(context.getContext()));
        if (expressions.isEmpty()) {
            return this.getOperator().emptyValue();
        }
        if (expressions.size() == 1) {
            return expressions.get(0);
        }
        for (Expression expression : expressions) {
            if (!(expression instanceof MathValue)) {
                return this.toCalculation(expressions);
            }
        }
        return Operators.calculate(expressions, this.getOperator());
    }

    @Override
    @NotNull
    default T combine(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer) {
        List<Expression> expressions = this.composeExpressions(context, transformer);
        Preconditions.checkArgument(expressions.size() >= 2, "There must be at least two expression");
        return this.toCalculation(expressions);
    }

    @Override
    @NotNull
    default Expression combineAsExpression(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer) {
        List<Expression> expressions = this.composeExpressions(context, transformer);
        return switch (expressions.size()) {
            case 0 -> this.getOperator().emptyValue();
            case 1 -> expressions.get(0);
            default -> this.toCalculation(expressions);
        };
    }

    @NotNull
    List<Expression> composeExpressions(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer);

    @NotNull
    T toCalculation(@NotNull List<Expression> expressions);
}
