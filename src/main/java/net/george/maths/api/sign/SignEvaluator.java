package net.george.maths.api.sign;

import net.george.maths.api.basic.Expression;
import net.george.maths.api.value.IntegerValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;

@NonExtendable
public class SignEvaluator {
    private SignEvaluator() {
    }

    @NotNull
    public static Sign add(@NotNull Sign a, @NotNull Sign b) {
        if (a == Sign.ZERO) {
            return b;
        }
        if (b == Sign.ZERO) {
            return a;
        }
        return switch (a) {
            case POSITIVE -> switch (b) {
                case POSITIVE, NON_NEGATIVE -> Sign.POSITIVE;
                default -> Sign.UNKNOWN;
            };
            case NEGATIVE -> switch (b) {
                case NEGATIVE, NON_POSITIVE -> Sign.NEGATIVE;
                default -> Sign.UNKNOWN;
            };
            case NON_NEGATIVE -> switch (b) {
                case POSITIVE -> Sign.POSITIVE;
                case NON_NEGATIVE -> Sign.NON_NEGATIVE;
                default -> Sign.UNKNOWN;
            };
            case NON_POSITIVE -> switch (b) {
                case NEGATIVE -> Sign.NEGATIVE;
                case NON_POSITIVE -> Sign.NON_POSITIVE;
                default -> Sign.UNKNOWN;
            };
            default -> Sign.UNKNOWN;
        };
    }

    @NotNull
    public static Sign multiply(@NotNull Sign a, @NotNull Sign b) {
        return Sign.with(a, b);
    }

    @NotNull
    public static Sign power(@NotNull Expression eBase, @NotNull Expression eExponent) {
        Sign base = eBase.simplify().getSign();
        Sign exponent = eExponent.simplify().getSign();
        if (eExponent instanceof IntegerValue integer && integer.getValue().equals(BigInteger.ZERO)) {
            return Sign.POSITIVE;
        }
        if (base == Sign.ZERO) {
            if (exponent == Sign.POSITIVE) {
                return Sign.ZERO;
            }
            return Sign.UNKNOWN;
        }
        if (exponent == Sign.ZERO) {
            return Sign.POSITIVE;
        }
        if (eExponent instanceof IntegerValue iEx) {
            if (iEx.getValue().testBit(0)) {
                return base;
            }
            return switch (base) {
                case POSITIVE, NEGATIVE -> Sign.POSITIVE;
                default -> Sign.NON_NEGATIVE;
            };
        }
        if (base == Sign.POSITIVE) {
            return Sign.POSITIVE;
        }
        if (base == Sign.NON_NEGATIVE) {
            return Sign.NON_NEGATIVE;
        }
        return Sign.UNKNOWN;
    }
}
