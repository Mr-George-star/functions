package net.george.maths.api.utils;

import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
}
