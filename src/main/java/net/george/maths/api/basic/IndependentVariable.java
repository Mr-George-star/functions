package net.george.maths.api.basic;

import com.google.common.base.Suppliers;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

public class IndependentVariable {
    public static final IndependentVariable I = of("i");
    public static final IndependentVariable J = of("j");
    public static final IndependentVariable K = of("k");

    private final String symbol;
    private final Supplier<SymbolValue> symbolValue;

    private IndependentVariable(@NotNull String symbol) {
        this.symbol = symbol;
        this.symbolValue = Suppliers.memoize(() -> SymbolValue.of(symbol));
    }

    @NotNull
    public static IndependentVariable of(@NotNull String symbol) {
        return new IndependentVariable(symbol);
    }

    @NotNull
    public String getSymbol() {
        return this.symbol;
    }

    @NotNull
    public SymbolValue toSymbol() {
        return this.symbolValue.get();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        IndependentVariable that = (IndependentVariable) object;
        return Objects.equals(this.symbol, that.symbol);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.symbol);
    }

    @Override
    @NotNull
    public String toString() {
        return "ISymbol(" + this.symbol + ")";
    }
}
