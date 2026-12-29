package net.george.maths.api.basic;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.george.maths.api.MathValue;
import net.george.maths.api.utils.PowerPair;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Consumer;

public interface Monomial {
    @NotNull
    Optional<MathValue<?>> getCoefficient();

    @NotNull
    Optional<ObjectSet<PowerPair>> getPowers();

    default boolean isMonomialized() {
        return this.getCoefficient().isPresent() && this.getPowers().isPresent();
    }

    default void ifMonomialized(@NotNull Consumer<? super Monomial> monomializedAction,
                                @NotNull Consumer<? super Monomial> unmonomializedAction) {
        if (this.isMonomialized()) {
            monomializedAction.accept(this);
        } else {
            unmonomializedAction.accept(this);
        }
    }

    default int getTotalDegree() {
        return this.getPowers().orElseThrow().stream().mapToInt(PowerPair::getExponent).sum();
    }

    default int getPower(SymbolValue symbol) {
        return this.getPowers()
                .orElseThrow()
                .stream()
                .filter(pair -> pair.getBase().equals(symbol))
                .mapToInt(PowerPair::getExponent)
                .findFirst()
                .orElse(0);
    }
}
