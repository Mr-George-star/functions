package net.george.maths.api.value.symbol;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.george.maths.api.VariableExpression;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.FractionExpression;
import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.CheckReturnValue;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.OptionalInt;

public final class SetSymbolValue<T extends Expression> extends AbstractSymbolValue {
    private final SymbolValue symbol;
    private final T value;

    private SetSymbolValue(@NotNull SymbolValue symbol, @NotNull T value) {
        this.symbol = symbol;
        this.value = value;
    }

    @NotNull
    public static <T extends Expression> SetSymbolValue<T> of(@NotNull SymbolValue symbol, @NotNull T initial) {
        return new SetSymbolValue<>(symbol, initial);
    }

    @NotNull
    public static <T extends Expression> Factory<T> ofFactory(@NotNull SymbolValue symbol) {
        return new Factory<>(symbol);
    }

    @NotNull
    public SymbolValue getSymbol() {
        return this.symbol;
    }

    @NotNull
    public T getValue() {
        return this.value;
    }

    @CheckReturnValue
    @NotNull
    public SetSymbolValue<T> updateValue(@NotNull T value) {
        return of(this.symbol, value);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        return this.value;
    }

    @Override
    public boolean isConstant() {
        return this.value.isConstant();
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return FractionExpression.reciprocal(this.value);
    }

    @Override
    @NotNull
    public Sign getSign() {
        return this.value.getSign();
    }

    @Override
    @NotNull
    public Expression negate() {
        return this.value.negate();
    }

    @Override
    @NotNull
    public ComparisonResult compareTo(@NotNull Context context, @NotNull ArithmeticExpression other) {
        if (other instanceof InfinityExpression infinity) {
            return infinity.isPositive() ? ComparisonResult.LESS : ComparisonResult.GREATER;
        }
        ArithmeticExpression evaluated = other.evaluate(context);
        if (other == evaluated) {
            return ComparisonResult.UNKNOWN;
        }
        return this.value.compareTo(context, evaluated);
    }

    @Override
    public boolean containsAlgebra() {
        return VariableExpression.containsAlgebra(this.value);
    }

    @Override
    @NotNull
    public OptionalInt getHighestDegree() {
        if (this.value instanceof VariableExpression expression) {
            return expression.getHighestDegree();
        } else {
            return OptionalInt.of(0);
        }
    }

    @Override
    @NotNull
    public ObjectSet<SymbolValue> getVariables() {
        if (this.value instanceof SymbolValue variable) {
            return ObjectSet.of(variable);
        } else {
            return ObjectSets.emptySet();
        }
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        SetSymbolValue<?> that = (SetSymbolValue<?>) object;
        return Objects.equals(this.symbol, that.symbol) && Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.symbol, this.value);
    }

    @Override
    @NotNull
    public String toString() {
        return this.symbol + "=" + this.value;
    }

    public static final class Factory<T extends Expression> {
        private final SymbolValue symbol;

        private Factory(@NotNull SymbolValue symbol) {
            this.symbol = symbol;
        }

        public SetSymbolValue<T> build(@NotNull T value) {
            return new SetSymbolValue<>(this.symbol, value);
        }
    }
}
