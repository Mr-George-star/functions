package net.george.maths.api.equation;

import net.george.maths.api.ArithmeticExpression;

public interface Equation {
    static Equation of(ArithmeticExpression left, ArithmeticExpression right) {
        return new BasicEquation(left, right);
    }

    ArithmeticExpression getLeft();

    ArithmeticExpression getRight();
}
