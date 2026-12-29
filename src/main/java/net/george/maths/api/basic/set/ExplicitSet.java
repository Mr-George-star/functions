package net.george.maths.api.basic.set;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;
import java.util.stream.Collectors;

public final class ExplicitSet implements MathSet {
    private final ObjectSet<ArithmeticExpression> elements;

    private ExplicitSet(@NotNull Collection<ArithmeticExpression> elements) {
        this.elements = new ObjectOpenHashSet<>(elements);
    }

    @NotNull
    public static ExplicitSet of(@NotNull Collection<ArithmeticExpression> elements) {
        if (elements.isEmpty()) {
            throw new IllegalArgumentException("An explicit set cannot be empty");
        }
        return new ExplicitSet(elements);
    }

    @NotNull
    public static ExplicitSet of(@NotNull ArithmeticExpression... elements) {
        return of(Arrays.stream(elements).collect(Collectors.toSet()));
    }

    @UnmodifiableView
    @NotNull
    public Set<ArithmeticExpression> getElements() {
        return Collections.unmodifiableSet(this.elements);
    }

    @Override
    public boolean contains(@NotNull Context context, @NotNull ArithmeticExpression element) {
        return this.elements.contains(element);
    }

    @Override
    public boolean isEmpty(@NotNull Context context) {
        return this.elements.isEmpty();
    }

    @Override
    public boolean isFinite() {
        return true;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        ExplicitSet that = (ExplicitSet) object;
        return Objects.equals(this.elements, that.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.elements);
    }

    @Override
    @NotNull
    public String toString() {
        return this.elements.stream()
                .map(Object::toString)
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
