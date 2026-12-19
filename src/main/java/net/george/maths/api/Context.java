package net.george.maths.api;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.value.symbol.SymbolValue;

import java.util.Optional;

public class Context {
    private final Object2ObjectOpenHashMap<SymbolValue, Expression> symbols = new Object2ObjectOpenHashMap<>();

    private Context() {}

    public static Context create() {
        return new Context();
    }

    public boolean contains(SymbolValue key) {
        return this.symbols.containsKey(key);
    }

    public Context set(SymbolValue key, Expression value) {
        if (this.contains(key)) {
            this.symbols.replace(key, value);
        } else {
            this.symbols.put(key, value);
        }
        return this;
    }

    public Context copy() {
        Context result = create();
        result.symbols.putAll(this.symbols);
        return result;
    }

    public Optional<Expression> getValue(SymbolValue key) {
        return Optional.ofNullable(this.symbols.get(key));
    }
}
