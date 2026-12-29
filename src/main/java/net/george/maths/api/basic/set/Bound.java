package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class Bound {
    private final BoundType type;
    private final boolean isUpper;
    private final ArithmeticExpression bound;

    Bound(@NotNull BoundType type, boolean isUpper, @NotNull ArithmeticExpression bound) {
        this.type = type;
        this.isUpper = isUpper;
        this.bound = bound;
    }

    @NotNull
    public BoundType getType() {
        return this.type;
    }

    @NotNull
    public ArithmeticExpression getBound() {
        return this.bound;
    }

    @NotNull
    public String getSign() {
        return this.isUpper ? this.type.getUpperSign() : this.type.getLowerSign();
    }

    public boolean isInBound(@NotNull Context context, @NotNull ArithmeticExpression value) {
        return this.type.isInBound(context, this.isUpper, this.bound, value);
    }

    @NotNull
    public Bound mergeForUnion(@NotNull Context context, @NotNull Bound other) {
        if (this.isUpper == other.isUpper) {
            ComparisonResult result = this.bound.compareTo(context, other.bound);
            return switch (result) {
                case LESS -> this.isUpper ? other : this;
                case EQUAL -> new Bound(this.type.combineForUnion(other.type), this.isUpper, this.bound);
                case GREATER -> this.isUpper ? this : other;
                default -> throw new IllegalStateException("Cannot compare bounds");
            };
        } else {
            throw new IllegalStateException("Cannot combine bounds with different usages");
        }
    }

    @NotNull
    public Bound mergeForIntersection(@NotNull Context context, @NotNull Bound other) {
        if (this.isUpper == other.isUpper) {
            ComparisonResult result = this.bound.compareTo(context, other.bound);
            return switch (result) {
                case LESS -> this.isUpper ? this : other;
                case EQUAL -> new Bound(this.type.combineForIntersection(other.type), this.isUpper, this.bound);
                case GREATER -> this.isUpper ? other : this;
                default -> throw new IllegalStateException("Cannot compare bounds");
            };
        } else {
            throw new IllegalStateException("Cannot combine bounds with different usages");
        }
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        Bound bound = (Bound) object;
        return this.isUpper == bound.isUpper && this.type == bound.type && Objects.equals(this.bound, bound.bound);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.type, this.isUpper, this.bound);
    }
}
