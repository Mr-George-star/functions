package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class DifferenceSet implements MathSet {
    private final MathSet minuend;
    private final MathSet others;

    DifferenceSet(@NotNull MathSet minuend, @NotNull MathSet others) {
        this.minuend = minuend;
        this.others = others;
    }

    @NotNull
    public MathSet getMinuend() {
        return this.minuend;
    }

    @NotNull
    public MathSet getOthers() {
        return this.others;
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        return this.minuend.contains(context, element) && !this.others.contains(context, element);
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
        return this.minuend.isEmpty(context);
    }

    @Override
    public boolean isFinite() {
        return this.minuend.isFinite();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        DifferenceSet that = (DifferenceSet) object;
        return Objects.equals(this.minuend, that.minuend) && Objects.equals(this.others, that.others);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.minuend, this.others);
    }

    @Override
    @NotNull
    public String toString() {
        return this.minuend + "\\" + this.others;
    }
}
