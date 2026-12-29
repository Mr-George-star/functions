package net.george.maths.api.utils;

import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class PowerPair {
    private final SymbolValue base;
    private final Integer exponent;

    private PowerPair(@NotNull SymbolValue base, @NotNull Integer exponent) {
        this.base = base;
        this.exponent = exponent;
    }

    @NotNull
    public static PowerPair of(@NotNull SymbolValue base, @NotNull Integer exponent) {
        return new PowerPair(base, exponent);
    }

    @NotNull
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

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        PowerPair powerPair = (PowerPair) object;
        return Objects.equals(this.base, powerPair.base) && Objects.equals(this.exponent, powerPair.exponent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.base, this.exponent);
    }

    @Override
    @NotNull
    public String toString() {
        return "PowerPair[" + this.base + '^' + this.exponent + ']';
    }
}
