package net.george.maths.api;

import net.george.maths.api.basic.Expression;

public interface AlgebraContainer {
    static boolean isOf(Expression expression) {
        return expression instanceof AlgebraContainer;
    }

    boolean containsAlgebra();
}
