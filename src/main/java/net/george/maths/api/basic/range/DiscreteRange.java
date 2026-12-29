package net.george.maths.api.basic.range;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.IntIterable;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import net.george.maths.api.Config;
import net.george.maths.api.Context;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.value.IntegerValue;
import org.jetbrains.annotations.NotNull;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Supplier;

public abstract sealed class DiscreteRange {
    protected final Expression initial;
    protected final Expression max;
    protected final Expression interval;

    private DiscreteRange(@NotNull Expression initial, @NotNull Expression max, @NotNull Expression interval) {
        this.initial = initial;
        this.max = max;
        this.interval = interval;
    }

    @NotNull
    public static Created of(@NotNull Expression initial, @NotNull Expression max, @NotNull Expression interval) {
        return new Created(initial, max, interval);
    }

    @NotNull
    public static Created of(int initial, int max, int interval) {
        return of(IntegerValue.of(initial), IntegerValue.of(max), IntegerValue.of(interval));
    }

    @NotNull
    public Expression getInitial() {
        return this.initial;
    }

    @NotNull
    public Expression getMax() {
        return this.max;
    }

    @NotNull
    public Expression getInterval() {
        return this.interval;
    }

    public static final class Created extends DiscreteRange {
        private Created(@NotNull Expression initial, @NotNull Expression max, @NotNull Expression internal) {
            super(initial, max, internal);
        }

        @NotNull
        public Evaluated evaluate(@NotNull Context context) {
            Expression evaluatedInitial = this.initial.evaluate(context);
            Expression evaluatedMax = this.max.evaluate(context);
            Expression evaluatedInterval = this.interval.evaluate(context);
            if (evaluatedInitial instanceof IntegerValue iInitial &&
                    evaluatedMax instanceof IntegerValue iMax &&
                    evaluatedInterval instanceof IntegerValue iInterval) {
                return new Evaluated(iInitial, iMax, iInterval);
            } else {
                throw new IllegalStateException("Parameters can't be evaluated into IntegerValue! initial=%s, max=%s, interval=%s"
                        .formatted(evaluatedInitial, evaluatedMax, evaluatedInterval));
            }
        }

        @Override
        public boolean equals(Object object) {
            if (object == null || this.getClass() != object.getClass()) {
                return false;
            }
            DiscreteRange integers = (DiscreteRange) object;
            return Objects.equals(this.initial, integers.initial) &&
                    Objects.equals(this.max, integers.max) &&
                    Objects.equals(this.interval, integers.interval);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.initial, this.max, this.interval);
        }

        @Override
        @NotNull
        public String toString() {
            return "DiscreteRange[" +
                    "initial=" + this.initial +
                    ", max=" + this.max +
                    ", interval=" + this.interval +
                    ']';
        }
    }

    public static final class Evaluated extends DiscreteRange implements IntIterable {
        private final Supplier<IntIterator> iteratorSupplier;

        private Evaluated(@NotNull IntegerValue initial, @NotNull IntegerValue max, @NotNull IntegerValue interval) {
            super(initial, max, interval);
            Preconditions.checkState(!interval.getSign().isZero(), "Interval can't be 0!");

            int vInitial = initial.getValue().intValueExact();
            int vMax = max.getValue().intValueExact();
            int vInterval = interval.getValue().intValueExact();

            boolean isEmptyRange = isEmptyRange(vInterval, vInitial, vMax);
            if (isEmptyRange) {
                this.iteratorSupplier = () -> IntIterators.EMPTY_ITERATOR;
            } else {
                this.iteratorSupplier = () -> new IntIterator() {
                    int current = vInitial;

                    @Override
                    public int nextInt() {
                        if (!this.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        int result = this.current;
                        this.current += vInterval;
                        return result;
                    }

                    @Override
                    public boolean hasNext() {
                        return vInterval > 0 ? (this.current - 1) < vMax : (this.current + 1) > vMax;
                    }
                };
            }
        }

        private static boolean isEmptyRange(int interval, int initial, int max) {
            if (interval > 0) {
                if (initial > max) {
                    if (Config.allowEmptyRange) {
                        return true;
                    } else {
                        throw new ArithmeticException("The expression is meaningless (initial > max)");
                    }
                }
            } else {
                if (initial < max) {
                    if (Config.allowEmptyRange) {
                        return true;
                    } else {
                        throw new ArithmeticException("The expression is meaningless (initial < max)");
                    }
                }
            }
            return false;
        }

        @Override
        @NotNull
        public IntIterator iterator() {
            return this.iteratorSupplier.get();
        }
    }
}
