package net.george.maths.api.sign;

import org.jetbrains.annotations.NotNull;

public enum Sign {
    POSITIVE,
    NEGATIVE,
    ZERO,
    NON_NEGATIVE,
    NON_POSITIVE,
    UNKNOWN;

    @NotNull
    public static Sign fromSignum(int signum) {
        if (signum > 0) {
            return POSITIVE;
        } else if (signum < 0) {
            return NEGATIVE;
        } else {
            return ZERO;
        }
    }

    @SuppressWarnings("DuplicateBranchesInSwitch")
    @NotNull
    public static Sign with(@NotNull Sign a, @NotNull Sign b) {
        return switch (a) {
            case ZERO -> ZERO;
            case POSITIVE -> switch (b) {
                case POSITIVE -> POSITIVE;
                case NEGATIVE -> NEGATIVE;
                case ZERO -> ZERO;
                case NON_NEGATIVE -> NON_NEGATIVE;
                case NON_POSITIVE -> NON_POSITIVE;
                default -> UNKNOWN;
            };
            case NEGATIVE -> switch (b) {
                case POSITIVE -> NEGATIVE;
                case NEGATIVE -> POSITIVE;
                case ZERO -> ZERO;
                case NON_NEGATIVE -> NON_POSITIVE;
                case NON_POSITIVE -> NON_NEGATIVE;
                default -> UNKNOWN;
            };
            case NON_NEGATIVE -> switch (b) {
                case POSITIVE -> NON_NEGATIVE;
                case NEGATIVE -> NON_POSITIVE;
                case ZERO -> ZERO;
                case NON_NEGATIVE -> NON_NEGATIVE;
                case NON_POSITIVE -> UNKNOWN;
                default -> UNKNOWN;
            };
            case NON_POSITIVE -> switch (b) {
                case POSITIVE -> NON_POSITIVE;
                case NEGATIVE -> NON_NEGATIVE;
                case ZERO -> ZERO;
                case NON_NEGATIVE -> UNKNOWN;
                case NON_POSITIVE -> NON_POSITIVE;
                default -> UNKNOWN;
            };
            default -> UNKNOWN;
        };
    }

    public boolean isDefinitelyPositive() {
        return this == POSITIVE;
    }

    public boolean isDefinitelyNegative() {
        return this == NEGATIVE;
    }

    public boolean isNonNegative() {
        return this == POSITIVE || this == NON_NEGATIVE || this == ZERO;
    }

    public boolean isNonPositive() {
        return this == NEGATIVE || this == NON_POSITIVE || this == ZERO;
    }

    public boolean isZero() {
        return this == ZERO;
    }

    public boolean isKnown() {
        return this != UNKNOWN;
    }
}
