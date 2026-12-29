package net.george.maths.api;

import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;

public interface AlgebraContainer {
    static boolean isOf(@NotNull Expression expression) {
        return expression instanceof AlgebraContainer;
    }

    boolean containsAlgebra();
}
