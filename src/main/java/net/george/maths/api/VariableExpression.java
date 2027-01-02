package net.george.maths.api;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.OptionalInt;

public interface VariableExpression {
    static boolean containsAlgebra(@NotNull ArithmeticExpression term) {
        return term instanceof VariableExpression expression && expression.containsAlgebra();
    }

    boolean containsAlgebra();

    @NotNull
    OptionalInt getHighestDegree();

    @NotNull
    ObjectSet<SymbolValue> getVariables();
}
