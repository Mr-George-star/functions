package net.george.maths.api.equation;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.george.maths.api.equation.solver.LinearEquationSolver;
import net.george.maths.api.equation.solver.QuadraticEquationSolver;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class EquationSolvers {
    public static final EquationSolvers INSTANCE = new EquationSolvers();
    private final List<EquationSolver> solvers = new ObjectArrayList<>();

    private EquationSolvers() {
    }

    public void register(@NotNull EquationSolver solver) {
        this.solvers.add(solver);
    }

    @NotNull
    public EquationSolution solve(@NotNull SimplestEquation equation) {
        for (EquationSolver solver : this.solvers) {
            if (solver.canSolve(equation)) {
                return solver.solve(equation);
            }
        }
        return EquationSolution.unsolvable();
    }

    static {
        INSTANCE.register(LinearEquationSolver.INSTANCE);
        INSTANCE.register(QuadraticEquationSolver.INSTANCE);
    }
}
