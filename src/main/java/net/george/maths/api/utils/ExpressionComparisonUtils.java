package net.george.maths.api.utils;

import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.MultiplyExpression;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@NonExtendable
public class ExpressionComparisonUtils {
    private ExpressionComparisonUtils() {
    }

    public static boolean areProportional(@NotNull List<Expression> a, @NotNull List<Expression> b) {
        if (a.size() != b.size()) {
            return false;
        }
        int n = a.size();
        if (n == 0) {
            return true;
        }

        int pivot = -1;
        for (int i = 0; i < n; i++) {
            if (!a.get(i).isZero() || !b.get(i).isZero()) {
                pivot = i;
                break;
            }
        }
        if (pivot == -1) {
            return true;
        }

        Expression aPivot = a.get(pivot);
        Expression bPivot = b.get(pivot);

        for (int j = 0; j < n; j++) {
            Expression left = MultiplyExpression.of(a.get(j), bPivot).simplify();
            Expression right = MultiplyExpression.of(aPivot, b.get(j)).simplify();
            if (!left.equals(right)) {
                return false;
            }
        }
        return n != 1 || a.get(0).equals(b.get(0));
    }
}
