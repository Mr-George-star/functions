package net.george.maths.api.equation;

import org.jetbrains.annotations.NotNull;

public interface EquationSolver {
    boolean canSolve(@NotNull SimplestEquation equation);

    @NotNull
    EquationSolution solve(@NotNull SimplestEquation equation);
}
