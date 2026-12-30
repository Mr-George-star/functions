package net.george.maths.api.utils;

import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.FractionExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class SimplificationUtils {
    public static boolean isOne(@NotNull Expression expression) {
        if (expression instanceof MathValue<?> value) {
            return value.isOne();
        }
        return false;
    }

    @NotNull
    public static Expression[] mergeExpressions(@NotNull Expression term, @Nullable Expression[] others) {
        if (others == null) {
            return new Expression[]{term};
        }
        Expression[] result = new Expression[others.length + 1];
        result[0] = term;
        System.arraycopy(others, 0, result, 1, others.length);
        return result;
    }

    @NotNull
    public static Optional<Expression> findProportion(@NotNull List<Expression> a, @NotNull List<Expression> b) {
        if (a.size() != b.size()) {
            return Optional.empty();
        }
        int n = a.size();
        if (n == 0) {
            return Optional.of(MathValue.ZERO);
        }

        int pivot = -1;
        for (int i = 0; i < n; i++) {
            if (!a.get(i).isZero() || !b.get(i).isZero()) {
                pivot = i;
                break;
            }
        }
        if (pivot == -1) {
            return Optional.of(MathValue.ZERO);
        }

        Expression aPivot = a.get(pivot);
        Expression bPivot = b.get(pivot);
        if (bPivot.isZero()) {
            return Optional.empty();
        }

        for (int j = 0; j < n; j++) {
            Expression left = MultiplyExpression.of(a.get(j), bPivot).simplify();
            Expression right = MultiplyExpression.of(aPivot, b.get(j)).simplify();
            if (!left.equals(right)) {
                return Optional.empty();
            }
        }
        return Optional.of(FractionExpression.of(aPivot, bPivot).evaluate(Context.create()));
    }
}
