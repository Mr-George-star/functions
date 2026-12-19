package net.george.maths.api.utils;

public enum ComparisonResult {
    LESS,
    EQUAL,
    GREATER,
    UNKNOWN,
    INCOMPARABLE;

    public static ComparisonResult fromComparable(int result) {
        return result < 0 ? LESS : result > 0 ? GREATER : EQUAL;
    }

    public int toComparable() {
        return switch (this) {
            case LESS -> -1;
            case EQUAL -> 0;
            case GREATER -> 1;
            case UNKNOWN, INCOMPARABLE -> throw new IllegalStateException("Comparison result is not definite");
        };
    }
}
