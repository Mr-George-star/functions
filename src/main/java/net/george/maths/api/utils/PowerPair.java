package net.george.maths.api.utils;

import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

public final class PowerPair {
    private final SymbolValue base;
    private final Integer exponent;

    private PowerPair(@NotNull SymbolValue base, @NotNull Integer exponent) {
        this.base = base;
        this.exponent = exponent;
    }

    public static PowerPair of(@NotNull SymbolValue base, @NotNull Integer exponent) {
        return new PowerPair(base, exponent);
    }

    public static PowerPair of(@NotNull SymbolValue base) {
        return of(base, 1);
    }

    @NotNull
    public SymbolValue getBase() {
        return this.base;
    }

    @NotNull
    public Integer getExponent() {
        return this.exponent;
    }
}
