package net.george.maths.api.equation;

import net.george.maths.api.basic.Expression;
import net.george.maths.api.feature.UnsupportedInEquation;
import org.jetbrains.annotations.NotNull;

public interface Equation {
    @NotNull
    static Equation of(@NotNull Expression left, @NotNull Expression right) {
        if (left instanceof UnsupportedInEquation) {
            throw UnsupportedInEquation.EXCEPTION.apply(left.toString());
        }
        if (right instanceof UnsupportedInEquation) {
            throw UnsupportedInEquation.EXCEPTION.apply(right.toString());
        }
        return new Equation() {
            @Override
            @NotNull
            public Expression getLeft() {
                return left;
            }

            @Override
            @NotNull
            public Expression getRight() {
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
    Expression getLeft();

    @NotNull
    Expression getRight();

    @NotNull
    default SimplestEquation simplify() {
        return new SimplestEquation(this.getLeft(), this.getRight(), false);
    }

    @NotNull
    default EquationSolution solve() {
        return this.simplify().solve();
    }
}
