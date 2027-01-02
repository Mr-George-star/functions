package net.george.maths.api;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.value.symbol.SymbolValue;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class Context {
    private final Object2ObjectOpenHashMap<SymbolValue, Expression> symbols = new Object2ObjectOpenHashMap<>();

    private Context() {}

    @NotNull
    public static Context create() {
        return new Context();
    }

    public boolean contains(@NotNull SymbolValue key) {
        return this.symbols.containsKey(key);
    }

    public boolean isEmpty() {
        return this.symbols.isEmpty();
    }

    @NotNull
    public Context set(@NotNull SymbolValue key, @NotNull Expression value) {
        if (this.contains(key)) {
            this.symbols.replace(key, value);
        } else {
            this.symbols.put(key, value);
        }
        return this;
    }

    @NotNull
    public Context copy() {
        Context result = create();
        result.symbols.putAll(this.symbols);
        return result;
    }

    @NotNull
    public Optional<Expression> getValue(@NotNull SymbolValue key) {
        return Optional.ofNullable(this.symbols.get(key));
    }
}
