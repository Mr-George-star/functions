package net.george.maths.api.calculation.evaluator;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.operator.OperateFunction;
import net.george.maths.api.calculation.operator.Operators;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.utils.SimplificationUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.UnaryOperator;

public final class Evaluators {
    public static final BinaryEvaluator<AddExpression> ADD = new BinaryEvaluator<>() {
        @Override
        @NotNull
        public OperateFunction getOperator() {
            return Operators.ADD;
        }

        @Override
        @NotNull
        public List<Expression> composeExpressions(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer) {
            ObjectArrayList<Expression> result = new ObjectArrayList<>();
            for (Expression expression : context.getExpressions()) {
                addTerm(result, transformer.apply(expression));
            }
            return result;
        }

        private static void addTerm(@NotNull ObjectArrayList<Expression> terms, @NotNull Expression expression) {
            if (expression.isZero()) {
                return;
            }
            if (expression instanceof AddExpression addition) {
                for (Expression term : addition.getTerms()) {
                    addTerm(terms, term);
                }
                return;
            }
            Expression negated = expression.negate();
            if (terms.contains(negated)) {
                terms.remove(negated);
            } else {
                terms.add(expression);
            }
        }

        @Override
        @NotNull
        public AddExpression toCalculation(@NotNull List<Expression> expressions) {
            return AddExpression.of(expressions.toArray(Expression[]::new));
        }
    };
    public static final BinaryEvaluator<MultiplyExpression> MULTIPLY = new BinaryEvaluator<>() {
        @Override
        @NotNull
        public OperateFunction getOperator() {
            return Operators.MULTIPLY;
        }

        @Override
        @NotNull
        public List<Expression> composeExpressions(@NotNull EvaluationContext context, @NotNull UnaryOperator<Expression> transformer) {
            ObjectArrayList<Expression> result = new ObjectArrayList<>();
            for (Expression expression : context.getExpressions()) {
                Expression transformed = transformer.apply(expression);
                if (transformed.isZero()) {
                    return ObjectList.of(MathValue.ZERO);
                }
                if (SimplificationUtils.isOne(transformed)) {
                    continue;
                }
                if (transformed instanceof MultiplyExpression multiplication) {
                    result.addAll(multiplication.getTerms());
                } else {
                    result.add(transformed);
                }
            }
            return result;
        }

        @Override
        @NotNull
        public MultiplyExpression toCalculation(@NotNull List<Expression> expressions) {
            return MultiplyExpression.of(expressions.toArray(Expression[]::new));
        }
    };
    public static final Evaluator<PowerExpression> POWER = PowerEvaluator.INSTANCE;
}
