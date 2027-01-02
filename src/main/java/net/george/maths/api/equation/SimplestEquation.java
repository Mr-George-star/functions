package net.george.maths.api.equation;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class SimplestEquation implements Equation {
    private final Expression left;
    private final Expression right;
    private final boolean isNormalized;

    SimplestEquation(@NotNull Expression left, @NotNull Expression right, boolean isNormalized) {
        Expression factor = MultiplyExpression.of(left.getDenominatorProduct(), right.getDenominatorProduct());
        this.left = expandCompletely(MultiplyExpression.of(left, factor));
        this.right = expandCompletely(MultiplyExpression.of(right, factor));
        this.isNormalized = isNormalized;
    }

    @NotNull
    private static Expression expandCompletely(@NotNull Expression expression) {
        Expression previous;
        Expression current = expression;
        do {
            previous = current;
            current = current.expand().simplify();
        } while (!current.equals(previous));
        return current;
    }

    @NotNull
    public static ObjectList<Term> extractTerms(SimplestEquation equation) {
        ObjectList<Term> terms = new ObjectArrayList<>();
        boolean isLeftSide = true;
        for (Expression side : ObjectList.of(equation.left, equation.right)) {
            if (side instanceof AddExpression addition) {
                for (Expression expression : addition.getTerms()) {
                    terms.add(new Term(expression, expression.isConstant(), isLeftSide));
                }
            } else {
                terms.add(new Term(side, side.isConstant(), isLeftSide));
            }

            isLeftSide = false;
        }
        return terms;
    }

    @Override
    @NotNull
    public Expression getLeft() {
        return this.left;
    }

    @Override
    @NotNull
    public Expression getRight() {
        return this.right;
    }

    @Override
    @NotNull
    public SimplestEquation simplify() {
        return this;
    }

    @NotNull
    public SimplestEquation normalize() {
        if (this.isNormalized) {
            return this;
        }
        ObjectList<Expression> leftExpressions = new ObjectArrayList<>();
        ObjectList<Expression> rightExpressions = new ObjectArrayList<>();
        for (Term term : extractTerms(this)) {
            if (term.isConstant) {
                if (term.isLeftSide) {
                    rightExpressions.add(term.expression.negate());
                } else {
                    rightExpressions.add(term.expression);
                }
            } else {
                if (term.isLeftSide) {
                    leftExpressions.add(term.expression);
                } else {
                    leftExpressions.add(term.expression.negate());
                }
            }
        }
        Expression left;
        if (leftExpressions.isEmpty()) {
            left = MathValue.ZERO;
        } else if (leftExpressions.size() == 1) {
            left = leftExpressions.get(0);
        } else {
            left = AddExpression.of(leftExpressions);
        }
        Expression right;
        if (rightExpressions.isEmpty()) {
            right = MathValue.ZERO;
        } else if (rightExpressions.size() == 1) {
            right = rightExpressions.get(0);
        } else {
            right = AddExpression.of(rightExpressions);
        }
        if (this.isNormalized()) {
            return new SimplestEquation(left, right, true);
        } else {
            return new SimplestEquation(left, right, false).normalize();
        }
    }

    private boolean isNormalized() {
        return extractTerms(this).stream().noneMatch(term -> term.isLeftSide() && term.isConstant());
    }

    @NotNull
    public EquationSolution solve() {
        if (!this.isNormalized) {
            return this.normalize().solve();
        }
        if (this.left.equals(this.right)) {
            return EquationSolution.infinite(null);
        }
        if (this.left.isConstant() && this.right.isConstant()) {
            return EquationSolution.none();
        }
        return EquationSolvers.INSTANCE.solve(this);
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

    public record Term(Expression expression, boolean isConstant, boolean isLeftSide) {
    }
}
