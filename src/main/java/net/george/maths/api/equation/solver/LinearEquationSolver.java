package net.george.maths.api.equation.solver;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.*;
import net.george.maths.api.Context;
import net.george.maths.api.VariableExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.FractionExpression;
import net.george.maths.api.basic.Monomial;
import net.george.maths.api.basic.MonomialExpression;
import net.george.maths.api.equation.EquationSolution;
import net.george.maths.api.equation.EquationSolver;
import net.george.maths.api.equation.SimplestEquation;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.utils.SimplificationUtils;
import org.jetbrains.annotations.NotNull;

public final class LinearEquationSolver implements EquationSolver {
    public static final LinearEquationSolver INSTANCE = new LinearEquationSolver();

    private LinearEquationSolver() {
    }

    @Override
    public boolean canSolve(@NotNull SimplestEquation equation) {
        return equation.getLeft() instanceof VariableExpression expression
                && equation.getLeft() instanceof Monomial monomial
                && expression.getHighestDegree().orElse(-1) == 1
                && monomial.isMonomialized();
    }

    @Override
    @NotNull
    public EquationSolution solve(@NotNull SimplestEquation equation) {
        Monomial left = (Monomial) equation.getLeft();
        Expression right = equation.getRight();
        ObjectList<PowerPair> powers = new ObjectArrayList<>(left.getPowers().orElseThrow());

        Expression coefficient = left.getCoefficient().orElseThrow();
        if (coefficient.isZero()) {
            return equation.getRight().isZero() ? EquationSolution.infinite(null) : EquationSolution.none();
        }

        if (SimplificationUtils.isOne(coefficient)) {
            return this.getEquationSolution(powers, right);
        } else {
            Expression value = FractionExpression.of(right, coefficient).evaluate(Context.create());
            return this.getEquationSolution(powers, value);
        }
    }

    @NotNull
    private EquationSolution getEquationSolution(@NotNull ObjectList<PowerPair> powers, @NotNull Expression value) {
        if (powers.size() == 1) {
            return EquationSolution.solved(ObjectList.of(new EquationSolution.Solution(powers.get(0).getBase(), value)));
        } else {
            Expression key = MonomialExpression.of(powers.toArray(PowerPair[]::new));
            Preconditions.checkState(key instanceof Monomial);
            return EquationSolution.infinite(ObjectList.of(new EquationSolution.Solution((Monomial) key, value)));
        }
    }
}
