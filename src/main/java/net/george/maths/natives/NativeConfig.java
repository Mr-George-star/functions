package net.george.maths.natives;

import net.george.maths.api.utils.Fraction;
import org.jetbrains.annotations.NotNull;

public final class NativeConfig {
    public static final class FractionConfig {
        private static final int addThreshold = 896;
        private static final int multiplyThreshold = 1088;

        public static boolean add(@NotNull Fraction left, @NotNull Fraction right) {
            return Math.max(
                    Math.max(left.getNumerator().abs().bitLength(), left.getDenominator().bitLength()),
                    Math.max(right.getNumerator().abs().bitLength(), right.getDenominator().bitLength())
            ) >= addThreshold;
        }

        public static boolean multiply(@NotNull Fraction left, @NotNull Fraction right) {
            return Math.max(
                    Math.max(left.getNumerator().abs().bitLength(), left.getDenominator().bitLength()),
                    Math.max(right.getNumerator().abs().bitLength(), right.getDenominator().bitLength())
            ) >= multiplyThreshold;
        }

        public static boolean power(int bitLength, int exponent) {
            if (exponent >= 200) {
                return true;
            }
            if (bitLength >= 2048 && exponent >= 20) {
                return true;
            }
            if (bitLength >= 1024 && exponent >= 40) {
                return true;
            }
            if (bitLength >= 512 && exponent >= 40) {
                return true;
            }
            return bitLength >= 256 && exponent >= 50;
        }
    }
}
