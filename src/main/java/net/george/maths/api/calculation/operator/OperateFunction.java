package net.george.maths.api.calculation.operator;

import net.george.maths.api.MathValue;
import org.jetbrains.annotations.NotNull;

public interface OperateFunction {
    @NotNull
    MathValue<?> calculate(@NotNull MathValue<?> left, @NotNull MathValue<?> right);

    @NotNull
    MathValue<?> emptyValue();
}
