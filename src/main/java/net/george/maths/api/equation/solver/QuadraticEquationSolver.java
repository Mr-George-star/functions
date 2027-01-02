package net.george.maths.api.equation.solver;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.VariableExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.FractionExpression;
import net.george.maths.api.basic.Monomial;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.equation.EquationSolution;
import net.george.maths.api.equation.EquationSolver;
import net.george.maths.api.equation.SimplestEquation;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.value.RationalValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

public class QuadraticEquationSolver implements EquationSolver {
    public static final QuadraticEquationSolver INSTANCE = new QuadraticEquationSolver();

    private QuadraticEquationSolver() {
    }

    @Override
    public boolean canSolve(@NotNull SimplestEquation equation) {
        return equation.getLeft() instanceof VariableExpression expression
                && !VariableExpression.containsAlgebra(equation.getRight())
                && expression.getHighestDegree().orElse(-1) == 2
                && expression.getVariables().size() == 1;
    }

    @Override
    @NotNull
    public EquationSolution solve(@NotNull SimplestEquation equation) {
        Expression a = MathValue.ZERO;
        Expression b = MathValue.ZERO;
        Expression c = equation.getRight().negate();
        if (equation.getLeft() instanceof AddExpression addition) {
            for (int i = 0; i < 2; i++) {
                if (addition.getTerms().get(i) instanceof Monomial monomial) {
                    Preconditions.checkState(monomial.isMonomialized());
                    ObjectList<PowerPair> powers = new ObjectArrayList<>(monomial.getPowers().orElseThrow());
                    Preconditions.checkState(powers.size() == 1, "Powers actual: " + powers);
                    if (powers.get(0).getExponent() == 1) {
                        b = monomial.getCoefficient().orElseThrow();
                    } else {
                        a = monomial.getCoefficient().orElseThrow();
                    }
                }
            }
        } else if (equation.getLeft() instanceof Monomial monomial) {
            Preconditions.checkState(monomial.isMonomialized());
            a = monomial.getCoefficient().orElseThrow();
        }
        Preconditions.checkState(!a.isZero());

        Expression delta = AddExpression.of(
                PowerExpression.of(b, MathValue.wrap(2)),
                MultiplyExpression.of(MathValue.wrap(4), a, c).negate()).evaluate(Context.create());
        SymbolValue variable = new ObjectArrayList<>(((VariableExpression) equation.getLeft()).getVariables()).get(0);
        if (delta.getSign().isDefinitelyPositive()) {
            Expression first = FractionExpression.of(
                    AddExpression.of(b.negate(), PowerExpression.of(delta, RationalValue.of(1, 2))),
                    MultiplyExpression.of(MathValue.wrap(2), a)
            ).evaluate(Context.create());
            Expression second = FractionExpression.of(
                    AddExpression.of(b.negate(), PowerExpression.of(delta, RationalValue.of(1, 2)).negate()),
                    MultiplyExpression.of(MathValue.wrap(2), a)
            ).evaluate(Context.create());
            return EquationSolution.solved(ObjectList.of(
                    new EquationSolution.Solution(variable, first),
                    new EquationSolution.Solution(variable, second)
            ));
        } else if (delta.isZero()) {
            Expression result = FractionExpression.of(
                    b.negate(),
                    MultiplyExpression.of(MathValue.wrap(2), a)
            ).evaluate(Context.create());
            return EquationSolution.solved(ObjectLists.singleton(new EquationSolution.Solution(variable, result)));
        } else if (delta.getSign().isDefinitelyNegative()){
            return EquationSolution.unsolvable();
        } else {
            return EquationSolution.unsolvable();
        }
    }
}
