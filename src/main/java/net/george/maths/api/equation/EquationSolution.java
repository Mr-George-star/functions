package net.george.maths.api.equation;

import com.google.common.base.Predicates;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.Monomial;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public final class EquationSolution {
    private final Type type;
    private final Optional<ObjectList<Solution>> solutions;

    private EquationSolution(@NotNull Type type, @NotNull Optional<ObjectList<Solution>> solutions) {
        this.type = type;
        this.solutions = solutions;
    }

    private static EquationSolution of(@NotNull Type type, @NotNull Optional<ObjectList<Solution>> solutions) {
        if (!type.test(solutions)) {
            throw new ArithmeticException("The type does not match the solutions!");
        }
        return new EquationSolution(type, solutions);
    }

    @NotNull
    public static EquationSolution solved(@NotNull ObjectList<Solution> solutions) {
        return of(Type.SOLVED, Optional.of(solutions));
    }

    @NotNull
    public static EquationSolution infinite(@Nullable ObjectList<Solution> solutions) {
        return of(Type.INFINITE, Optional.ofNullable(solutions));
    }

    @NotNull
    public static EquationSolution none() {
        return of(Type.NONE, Optional.empty());
    }

    @NotNull
    public static EquationSolution unsolvable() {
        return of(Type.UNSOLVABLE, Optional.empty());
    }

    @NotNull
    public Type getType() {
        return this.type;
    }

    @NotNull
    public Optional<ObjectList<Solution>> getSolutions() {
        return this.solutions;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        EquationSolution that = (EquationSolution) object;
        return this.type == that.type && Objects.equals(this.solutions, that.solutions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.type, this.solutions);
    }

    @Override
    public String toString() {
        return "EquationSolution[" + this.type + ", " + this.solutions + ']';
    }

    public enum Type implements Predicate<Optional<ObjectList<Solution>>> {
        SOLVED(solutions -> solutions.isPresent() && !solutions.get().isEmpty()),
        INFINITE(Predicates.alwaysTrue()),
        NONE(Optional::isEmpty),
        UNSOLVABLE(Optional::isEmpty);

        private final Predicate<Optional<ObjectList<Solution>>> predicate;

        Type(@NotNull Predicate<Optional<ObjectList<Solution>>> predicate) {
            this.predicate = predicate;
        }

        @Override
        public boolean test(@NotNull Optional<ObjectList<Solution>> solutions) {
            return this.predicate.test(solutions);
        }
    }

    public record Solution(Monomial monomial, Expression value) {
    }
}
