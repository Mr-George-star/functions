package net.george.maths.api.equation;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.feature.UnsupportedInEquation;
import org.jetbrains.annotations.NotNull;

public interface Equation {
    @NotNull
    static Equation of(@NotNull ArithmeticExpression left, @NotNull ArithmeticExpression right) {
        if (left instanceof UnsupportedInEquation) {
            throw UnsupportedInEquation.EXCEPTION.apply(left.toString());
        }
        if (right instanceof UnsupportedInEquation) {
            throw UnsupportedInEquation.EXCEPTION.apply(right.toString());
        }
        return new Equation() {
            @Override
            public ArithmeticExpression getLeft() {
                return left;
            }

            @Override
            public ArithmeticExpression getRight() {
                return right;
            }

            @Override
            public boolean equals(Object obj) {
                throw new RuntimeException("Equality is not supported in non-simplest equations");
            }

            @Override
            public int hashCode() {
                throw new RuntimeException("Hash code is not supported in non-simplest equations");
            }

            @Override
            public String toString() {
                return left + " = " + right;
            }
        };
    }

    @NotNull
    ArithmeticExpression getLeft();

    @NotNull
    ArithmeticExpression getRight();

    @NotNull
    default SimplestEquation simplify() {
        return new SimplestEquation(this.getLeft(), this.getRight());
    }
}
