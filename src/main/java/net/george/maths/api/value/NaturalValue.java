package net.george.maths.api.value;

import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;

public final class NaturalValue extends IntegerValue {
    private NaturalValue(@NotNull BigInteger value) {
        super(value);
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Natural number cannot be negative!");
        }
    }

    @NotNull
    public static NaturalValue of(@NotNull BigInteger value) {
        return new NaturalValue(value);
    }

    @NotNull
    public static NaturalValue of(long value) {
        return of(BigInteger.valueOf(value));
    }

    @Override
    @NotNull
    public String toString() {
        return "N(" + this.value.toString() + ")";
    }
}
