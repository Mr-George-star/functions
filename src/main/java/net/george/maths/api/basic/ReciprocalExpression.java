package net.george.maths.api.basic;

import net.george.maths.api.AlgebraContainer;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.sign.Sign;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@Deprecated
public class ReciprocalExpression implements Expression, AlgebraContainer {
    private final Expression operand;

    private ReciprocalExpression(@NotNull Expression operand) {
        this.operand = operand;
    }

    @NotNull
    public static ReciprocalExpression of(@NotNull Expression operand) {
        return new ReciprocalExpression(operand);
    }

    @NotNull
    public Expression getOperand() {
        return this.operand;
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        Expression evaluated = this.operand.evaluate(context);
        if (evaluated instanceof MathValue<?> mathValue) {
            return MathValue.wrap(mathValue.getFraction().reciprocal());
        }
        return of(evaluated);
    }

    @Override
    @NotNull
    public Expression simplify() {
        Expression simplified = this.operand.simplify();
        if ((simplified instanceof AlgebraContainer container && container.containsAlgebra()) || !(simplified instanceof MathValue<?> value)) {
            return of(simplified);
        } else {
            return value;
        }
    }

    @Override
    @NotNull
    public Expression expand() {
        return of(this.operand.expand());
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return this.operand;
    }

    @Override
    @NotNull
    public Sign getSign() {
        return this.operand.getSign();
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    public boolean containsAlgebra() {
        return AlgebraContainer.isOf(this.operand);
    }

    @Override
    public String toString() {
        return "Reciprocal(" + this.operand + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        ReciprocalExpression that = (ReciprocalExpression) object;
        return Objects.equals(this.operand, that.operand);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.operand);
    }
}
