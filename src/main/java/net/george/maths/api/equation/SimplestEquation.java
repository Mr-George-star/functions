package net.george.maths.api.equation;

import net.george.maths.api.ArithmeticExpression;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class SimplestEquation implements Equation {
    private final ArithmeticExpression left;
    private final ArithmeticExpression right;

    SimplestEquation(@NotNull ArithmeticExpression left, @NotNull ArithmeticExpression right) {
        this.left = left.expand().simplify();
        this.right = right.expand().simplify();
    }

    @Override
    @NotNull
    public ArithmeticExpression getLeft() {
        return this.left;
    }

    @Override
    @NotNull
    public ArithmeticExpression getRight() {
        return this.right;
    }

    @Override
    @NotNull
    public SimplestEquation simplify() {
        return this;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        SimplestEquation that = (SimplestEquation) object;
        return (Objects.equals(this.left, that.left) && Objects.equals(this.right, that.right)) ||
                (Objects.equals(this.left, that.right) && Objects.equals(this.right, that.left));
    }

    @Override
    public int hashCode() {
        return Integer.rotateLeft(left.hashCode(), 16) + Integer.rotateLeft(right.hashCode(), 16);
    }

    @Override
    @NotNull
    public String toString() {
        return this.left + " = " + this.right;
    }
}
