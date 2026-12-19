package net.george.maths.api.basic.set;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.utils.ComparisonResult;

import java.util.Objects;

public final class Bound {
    private final BoundType type;
    private final boolean isUpper;
    private final ArithmeticExpression bound;

    Bound(BoundType type, boolean isUpper, ArithmeticExpression bound) {
        this.type = type;
        this.isUpper = isUpper;
        this.bound = bound;
    }

    public BoundType getType() {
        return this.type;
    }

    public ArithmeticExpression getBound() {
        return this.bound;
    }

    public String getSign() {
        return this.isUpper ? this.type.getUpperSign() : this.type.getLowerSign();
    }

    public boolean isInBound(Context context, ArithmeticExpression value) {
        return this.type.isInBound(context, this.isUpper, this.bound, value);
    }

    public Bound mergeForUnion(Context context, Bound other) {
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

    public Bound mergeForIntersection(Context context, Bound other) {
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
