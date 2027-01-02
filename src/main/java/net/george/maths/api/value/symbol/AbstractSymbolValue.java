package net.george.maths.api.value.symbol;

import net.george.maths.api.VariableExpression;
import net.george.maths.api.basic.Expression;
import org.jetbrains.annotations.NotNull;

public abstract sealed class AbstractSymbolValue implements Expression, VariableExpression permits SetSymbolValue, SymbolValue {
    @Override
    @NotNull
    public Expression simplify() {
        return this;
    }

    @Override
    @NotNull
    public Expression expand() {
        return this;
    }

    @Override
    public boolean containsAlgebra() {
        return true;
    }

    @Override
    public abstract String toString();

    @Override
    public abstract boolean equals(Object object);

    @Override
    public abstract int hashCode();
}
