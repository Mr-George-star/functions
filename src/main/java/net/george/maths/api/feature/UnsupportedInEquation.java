package net.george.maths.api.feature;

import java.util.function.Function;

public interface UnsupportedInEquation {
    Function<String, UnsupportedOperationException> EXCEPTION = expression -> {
        throw new UnsupportedOperationException("This expression is unsupported in equations: " + expression);
    };
}
