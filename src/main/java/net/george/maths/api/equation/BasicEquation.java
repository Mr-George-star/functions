package net.george.maths.api.equation;

import net.george.maths.api.ArithmeticExpression;

public class BasicEquation implements Equation {
    private final ArithmeticExpression left;
    private final ArithmeticExpression right;

    BasicEquation(ArithmeticExpression left, ArithmeticExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public ArithmeticExpression getLeft() {
        return this.left;
    }

    @Override
    public ArithmeticExpression getRight() {
        return this.right;
    }
}
