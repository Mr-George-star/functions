package net.george.maths.api.utils;

import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.value.IntegerValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;

@NonExtendable
public class ExpressionValidator {
    private ExpressionValidator() {
    }

    public static MathValue<?> requireMathValue(@NotNull Expression expression) {
        if (expression instanceof MathValue<?> value) {
            return value;
        } else {
            throw new IllegalArgumentException("Expected MathValue: " + expression);
        }
    }

    public static IntegerValue requireInteger(@NotNull Expression expression) {
        if (expression instanceof IntegerValue integer) {
            return integer;
        } else {
            throw new IllegalArgumentException("Expected IntegerValue: " + expression);
        }
    }
}
