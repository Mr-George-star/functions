package net.george.expand;

import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.value.symbol.SymbolValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class PowerExpressionExpandTests extends ExpandTest {
    private static final SymbolValue X = SymbolValue.X;
    private static final SymbolValue Y = SymbolValue.Y;
    private static final SymbolValue Z = SymbolValue.Z;
    private static final SymbolValue M = SymbolValue.M;
    private static final SymbolValue K = SymbolValue.K;
    private static final SymbolValue S = SymbolValue.S;

    @Test
    void test01FirstPowerOfASymbolIsTheSymbol() {
        assertExpanded(X, power(X, 1));
    }

    @Test
    void test02SquareOfASymbolIsExpanded() {
        assertExpanded(multiply(X, X), power(X, 2));
    }

    @Test
    void test03CubeOfASymbolIsExpanded() {
        assertExpanded(multiply(X, X, X), power(X, 3));
    }

    @Test
    void test04FourthPowerOfASymbolIsExpanded() {
        assertExpanded(multiply(X, X, X, X), power(X, 4));
    }

    @Test
    void test05SquareOfAConstantIsEvaluated() {
        assertExpanded(n(49), power(n(7), 2));
    }

    @Test
    void test06CubeOfANegativeConstantIsEvaluated() {
        assertExpanded(n(-27), power(n(-3), 3));
    }

    @Test
    void test07PositivePowerOfZeroIsZero() {
        assertExpanded(n(0), power(n(0), 5));
    }

    @Test
    void test08FirstPowerOfOneIsOne() {
        assertExpanded(n(1), power(n(1), 1));
    }

    @Test
    void test09ZeroExponentOfANonzeroSymbolIsOne() {
        assertExpanded(n(1), power(X, 0));
    }

    @Test
    void test10ZeroToTheZeroPowerIsRejected() {
        assertThrows(ArithmeticException.class, () -> power(n(0), 0).expand());
    }

    @Test
    void test11NegativeIntegerExponentIsNotDistributed() {
        assertExpanded(power(X, -1), power(X, -1));
    }

    @Test
    void test12NegativeExponentOfAProductRemainsAReciprocalPower() {
        assertExpanded(power(multiply(X, Y), -2), power(multiply(X, Y), -2));
    }

    @Test
    void test13SymbolicExponentIsNotExpandedAsARepeatedProduct() {
        assertExpanded(PowerExpression.of(X, Y), PowerExpression.of(X, Y));
    }

    @Test
    void test14NegativePowerOfABinomialIsNotSplitIntoTerms() {
        assertExpanded(power(add(X, Y), -1), power(add(X, Y), -1));
    }

    @Test
    void test15SquareOfABinomialProducesFourProducts() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(Y, X), multiply(Y, Y)),
                power(add(X, Y), 2));
    }

    @Test
    void test16CubeOfABinomialProducesEightProducts() {
        assertExpanded(
                add(multiply(X, X, X), multiply(X, X, Y), multiply(X, Y, X), multiply(X, Y, Y),
                        multiply(Y, X, X), multiply(Y, X, Y), multiply(Y, Y, X), multiply(Y, Y, Y)),
                power(add(X, Y), 3));
    }

    @Test
    void test17FourthPowerOfABinomialProducesSixteenProducts() {
        assertExpanded(
                add(multiply(X, X, X, X), multiply(X, X, X, Y), multiply(X, X, Y, X), multiply(X, X, Y, Y),
                        multiply(X, Y, X, X), multiply(X, Y, X, Y), multiply(X, Y, Y, X), multiply(X, Y, Y, Y),
                        multiply(Y, X, X, X), multiply(Y, X, X, Y), multiply(Y, X, Y, X), multiply(Y, X, Y, Y),
                        multiply(Y, Y, X, X), multiply(Y, Y, X, Y), multiply(Y, Y, Y, X), multiply(Y, Y, Y, Y)),
                power(add(X, Y), 4));
    }

    @Test
    void test18SquareOfATrinomialProducesNineProducts() {
        assertExpanded(
                add(multiply(X, Y, X, Y), multiply(X, Y, Z), multiply(X, Y, M),
                        multiply(Z, X, Y), multiply(Z, Z), multiply(Z, M),
                        multiply(M, X, Y), multiply(M, Z), multiply(M, M)),
                power(add(multiply(X, Y), Z, M), 2));
    }

    @Test
    void test19SquareOfANestedBinomialIsExpandedRecursively() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(X, Z),
                        multiply(Y, X), multiply(Y, Y), multiply(Y, Z),
                        multiply(Z, X), multiply(Z, Y), multiply(Z, Z)),
                power(add(add(X, Y), Z), 2));
    }

    @Test
    void test20SquareOfASumContainingAProductIsExpanded() {
        assertExpanded(
                add(multiply(X, Y, X, Y), multiply(X, Y, Z), multiply(Z, X, Y), multiply(Z, Z)),
                power(add(multiply(X, Y), Z), 2));
    }

    @Test
    void test21SquareOfAnExpressionWithThreeTermsAndAProductIsExpanded() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y, Z), multiply(X, M),
                        multiply(Y, Z, X), multiply(Y, Z, Y, Z), multiply(Y, Z, M),
                        multiply(M, X), multiply(M, Y, Z), multiply(M, M)),
                power(add(X, multiply(Y, Z), M), 2));
    }

    @Test
    void test22PowerOfASumContainingAnInnerPowerIsExpanded() {
        assertExpanded(
                add(multiply(X, X, X, X), multiply(X, X, Y), multiply(Y, X, X), multiply(Y, Y)),
                power(add(power(X, 2), Y), 2));
    }

    @Test
    void test23PowerOfASumContainingAnInnerProductIsExpanded() {
        assertExpanded(
                add(multiply(X, Y, X, Y), multiply(X, Y, M), multiply(M, X, Y), multiply(M, M)),
                power(add(multiply(X, Y), M), 2));
    }

    @Test
    void test24PowerOfAnAlreadyExpandedBinomialIsIdempotent() {
        assertIdempotent(power(add(X, Y), 2));
    }

    @Test
    void test25PowerOfAnAlreadyExpandedPolynomialIsIdempotent() {
        assertIdempotent(power(add(multiply(X, Y), add(Z, M)), 2));
    }

    @Test
    void test26PowerOfAProductRepeatsAllFactors() {
        assertExpanded(multiply(X, Y, X, Y, X, Y), power(multiply(X, Y), 3));
    }

    @Test
    void test27PowerOfAPowerCombinesThroughExpansion() {
        assertExpanded(multiply(X, X, X, X), power(power(X, 2), 2));
    }

    @Test
    void test28PowerOfAProductContainingASumIsFullyExpanded() {
        assertExpanded(
                add(multiply(X, Z, X, Z), multiply(X, Z, X, M), multiply(X, Z, Y, Z), multiply(X, Z, Y, M),
                        multiply(X, M, X, Z), multiply(X, M, X, M), multiply(X, M, Y, Z), multiply(X, M, Y, M),
                        multiply(Y, Z, X, Z), multiply(Y, Z, X, M), multiply(Y, Z, Y, Z), multiply(Y, Z, Y, M),
                        multiply(Y, M, X, Z), multiply(Y, M, X, M), multiply(Y, M, Y, Z), multiply(Y, M, Y, M)),
                power(multiply(add(X, Y), add(Z, M)), 2));
    }

    @Test
    void test29PowerOfASumWithNumericConstantIsExpanded() {
        assertExpanded(
                add(multiply(X, X), multiply(X, n(2)), multiply(n(2), X), n(4)),
                power(add(X, n(2)), 2));
    }

    @Test
    void test30CubeOfASumWithNumericConstantIsExpanded() {
        assertExpanded(
                add(multiply(X, X, X), multiply(X, X, n(2)), multiply(X, n(2), X), multiply(X, n(2), n(2)),
                        multiply(n(2), X, X), multiply(n(2), X, n(2)), multiply(n(2), n(2), X), n(8)),
                power(add(X, n(2)), 3));
    }

    @Test
    void test31PowerOfANegatedBinomialIsExpanded() {
        assertExpanded(
                add(multiply(n(-1), X, n(-1), X), multiply(n(-1), X, n(-1), Y),
                        multiply(n(-1), Y, n(-1), X), multiply(n(-1), Y, n(-1), Y)),
                power(add(X.negate(), Y.negate()), 2));
    }

    @Test
    void test32PowerOfASumWithThreeDifferentTermsIsExpanded() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(X, M), multiply(Y, X), multiply(Y, Y),
                        multiply(Y, M), multiply(M, X), multiply(M, Y), multiply(M, M)),
                power(add(X, Y, M), 2));
    }

    @Test
    void test33PowerOfASumContainingANestedSumIsExpanded() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(X, Z), multiply(Y, X), multiply(Y, Y),
                        multiply(Y, Z), multiply(Z, X), multiply(Z, Y), multiply(Z, Z)),
                power(add(X, add(Y, Z)), 2));
    }

    @Test
    void test34PositivePowerContainingAnIteratedSumIsExpanded() {
        assertExpanded(n(36), power(sigma(1, 3, 1, symbol -> symbol), 2));
    }

    @Test
    void test35PositivePowerContainingAnIteratedProductIsExpanded() {
        assertExpanded(n(36), power(product(1, 3, 1, symbol -> symbol), 2));
    }

    @Test
    void test36PowerOfAZeroValuedSummationIsZero() {
        assertExpanded(n(0), power(sigma(-1, 1, 1, symbol -> symbol), 2));
    }

    @Test
    void test37PowerOfANumericSummationIsEvaluated() {
        assertExpanded(n(196), power(sigma(1, 3, 1, symbol -> power(symbol, 2)), 2));
    }

    @Test
    void test38PowerOfASymbolicSumIsExpanded() {
        assertExpanded(
                add(multiply(n(6), X, n(6), X), multiply(n(6), X, Y),
                        multiply(Y, n(6), X), multiply(Y, Y)),
                power(add(sigma(1, 3, 1, symbol -> multiply(symbol, X)), Y), 2));
    }

    @Test
    void test39ComplexPowerExpansionIsIdempotent() {
        assertIdempotent(power(add(multiply(X, Y), add(Z, M), power(K, 2)), 3));
    }

    @Test
    void test40NestedPositivePowersAreIdempotent() {
        assertIdempotent(power(power(add(X, Y), 2), 2));
    }
}