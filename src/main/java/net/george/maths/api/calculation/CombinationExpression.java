package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.AlgebraicCalculation;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.FractionExpression;
import net.george.maths.api.feature.UnsupportedInEquation;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.ExpressionValidator;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.OptionalInt;

public class CombinationExpression implements AlgebraicCalculation, UnsupportedInEquation {
    private final IntegerValue n;
    private final IntegerValue k;

    private CombinationExpression(@NotNull IntegerValue n, @NotNull IntegerValue k) {
        if (n.getValue().compareTo(k.getValue()) < 0) {
            throw new IllegalArgumentException("n must be greater than or equal to k");
        }
        if (n.getValue().signum() < 0) {
            throw new ArithmeticException("n is not allowed to be a negative number!");
        }
        if (k.getValue().signum() < 0) {
            throw new ArithmeticException("k is not allowed to be a negative number!");
        }
        this.n = n;
        this.k = k;
    }

    @NotNull
    public static CombinationExpression of(@NotNull IntegerValue n, @NotNull IntegerValue k) {
        return new CombinationExpression(n, k);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        return MultiplyExpression.of(
                FactorialExpression.of(this.n),
                FractionExpression.reciprocal(MultiplyExpression.of(
                        FactorialExpression.of(this.k),
                        FactorialExpression.of(
                                ExpressionValidator.requireInteger(AddExpression.subtract(this.n, this.k).evaluate(context))
                        )
                ))).evaluate(context);
    }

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
    public boolean isConstant() {
        return true;
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return Sign.NON_NEGATIVE;
    }

    @Override
    public boolean containsAlgebra() {
        return false;
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        return OptionalInt.of(0);
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        return ObjectSets.emptySet();
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        CombinationExpression that = (CombinationExpression) object;
        return Objects.equals(this.n, that.n) && Objects.equals(this.k, that.k);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.n, this.k);
    }

    @Override
    @NotNull
    public String toString() {
        return "C(" + this.n + ", " + this.k + ")";
    }
}
