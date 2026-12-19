package net.george.maths.api.calculation;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterators;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.utils.ExpressionValidator;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@NonExtendable
public class Operators {
    public static final OperateFunction ADD = new OperateFunction() {
        @Override
        public MathValue<?> calculate(@NotNull MathValue<?> left, @NotNull MathValue<?> right) {
            return MathValue.wrap(left.getFraction().add(right.getFraction()));
        }

        @Override
        public MathValue<?> emptyValue() {
            return MathValue.ZERO;
        }
    };
    public static final OperateFunction MULTIPLY = new OperateFunction() {
        @Override
        public MathValue<?> calculate(@NotNull MathValue<?> left, @NotNull MathValue<?> right) {
            return MathValue.wrap(left.getFraction().multiply(right.getFraction()));
        }

        @Override
        public MathValue<?> emptyValue() {
            return MathValue.ONE;
        }
    };

    private Operators() {
    }

    @NotNull
    public static MathValue<?> calculate(@NotNull List<Expression> terms, @NotNull OperateFunction calculation) {
        ObjectIterator<Expression> iterator = ObjectIterators.asObjectIterator(terms.iterator());
        if (!iterator.hasNext()) {
            return calculation.emptyValue();
        }
        MathValue<?> result = ExpressionValidator.requireMathValue(iterator.next());
        if (!iterator.hasNext()) {
            return result;
        }
        while (iterator.hasNext()) {
            result = calculation.calculate(result, ExpressionValidator.requireMathValue(iterator.next()));
        }
        return result;
    }

    /* add */
    @NotNull
    public static MathValue<?> add(@NotNull MathValue<?> left, @NotNull MathValue<?> right) {
        return add(List.of(left, right));
    }

    @NotNull
    public static MathValue<?> add(@NotNull List<Expression> terms) {
        return calculate(terms, ADD);
    }

    /* multiply */
    @NotNull
    public static MathValue<?> multiply(@NotNull Expression left, @NotNull Expression right) {
        return multiply(List.of(left, right));
    }

    @NotNull
    public static MathValue<?> multiply(@NotNull List<Expression> terms) {
        return calculate(terms, MULTIPLY);
    }

    /* utils */
    @NotNull
    public static String debugString(@NotNull String operation, @NotNull List<Expression> terms) {
        StringBuilder builder = new StringBuilder(operation + '[');
        for (int i = 0; i < terms.size(); i++) {
            builder.append(terms.get(i).toString());
            if (i < terms.size() - 1) {
                builder.append(", ");
            }
        }
        builder.append(']');
        return builder.toString();
    }

    public interface OperateFunction {
        MathValue<?> calculate(@NotNull MathValue<?> left, @NotNull MathValue<?> right);

        MathValue<?> emptyValue();
    }
}
