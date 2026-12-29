package net.george.expand;

import net.george.maths.api.value.symbol.SymbolValue;
import org.junit.jupiter.api.Test;

public class AddExpressionExpandTests extends ExpandTest {
    private static final SymbolValue X = SymbolValue.X;
    private static final SymbolValue Y = SymbolValue.Y;
    private static final SymbolValue Z = SymbolValue.Z;
    private static final SymbolValue M = SymbolValue.M;
    private static final SymbolValue K = SymbolValue.K;
    private static final SymbolValue S = SymbolValue.S;

    @Test
    void test01TwoSymbolsRemainAnAddition() {
        assertExpanded(add(X, Y), add(X, Y));
    }

    @Test
    void test02NumericTermsArePreserved() {
        assertExpanded(n(5), add(n(2), n(3)));
    }

    @Test
    void test03RightNestedAdditionIsFlattened() {
        assertExpanded(add(X, Y, Z), add(X, add(Y, Z)));
    }

    @Test
    void test04LeftNestedAdditionIsFlattened() {
        assertExpanded(add(X, Y, Z), add(add(X, Y), Z));
    }

    @Test
    void test05BothSidesMayContainNestedAdditions() {
        assertExpanded(add(X, Y, Z, M), add(add(X, Y), add(Z, M)));
    }

    @Test
    void test06DeeplyNestedAdditionIsExpandedRecursively() {
        assertExpanded(add(X, Y, Z, M, K), add(X, add(Y, add(Z, add(M, K)))));
    }

    @Test
    void test07MultiplicationWithoutAdditionIsKept() {
        assertExpanded(add(multiply(X, Y), Z), add(multiply(X, Y), Z));
    }

    @Test
    void test08OneSumFactorInsideAProductIsDistributed() {
        assertExpanded(add(multiply(X, Z), multiply(Y, Z), K), add(multiply(add(X, Y), Z), K));
    }

    @Test
    void test09NestedProductInsideAnAdditionIsDistributed() {
        assertExpanded(add(multiply(X, Y), multiply(X, Z), M), add(multiply(X, add(Y, Z)), M));
    }

    @Test
    void test10TwoBinomialsInsideAProductAreDistributed() {
        assertExpanded(
                add(multiply(X, Z), multiply(X, M), multiply(Y, Z), multiply(Y, M), K),
                add(multiply(add(X, Y), add(Z, M)), K));
    }

    @Test
    void test11ThreeBinomialFactorsAreDistributed() {
        assertExpanded(
                add(multiply(X, Z, K), multiply(X, Z, S), multiply(X, M, K), multiply(X, M, S),
                        multiply(Y, Z, K), multiply(Y, Z, S), multiply(Y, M, K), multiply(Y, M, S), K),
                add(multiply(add(X, Y), add(Z, M), add(K, S)), K));
    }

    @Test
    void test12NestedProductOfSumsIsFullyDistributed() {
        assertExpanded(
                add(multiply(X, Z, M), multiply(X, Z), multiply(X, M), Y),
                add(multiply(X, add(multiply(Z, M), add(Z, M))), Y));
    }

    @Test
    void test13ProductContainingAnAlreadyNestedProductIsDistributed() {
        assertExpanded(
                add(multiply(X, Z, K), multiply(X, Z, S), multiply(Y, Z, K), multiply(Y, Z, S), M),
                add(multiply(add(X, Y), multiply(Z, add(K, S))), M));
    }

    @Test
    void test14SquareOfABinomialInsideAnAdditionIsExpanded() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(Y, X), multiply(Y, Y), Z),
                add(power(add(X, Y), 2), Z));
    }

    @Test
    void test15CubeOfABinomialInsideAnAdditionIsExpanded() {
        assertExpanded(
                add(multiply(X, X, X), multiply(X, X, Y), multiply(X, Y, X), multiply(X, Y, Y),
                        multiply(Y, X, X), multiply(Y, X, Y), multiply(Y, Y, X), multiply(Y, Y, Y), K),
                add(power(add(X, Y), 3), K));
    }

    @Test
    void test16SquareOfATrinomialIsExpanded() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(X, Z), multiply(Y, X), multiply(Y, Y),
                        multiply(Y, Z), multiply(Z, X), multiply(Z, Y), multiply(Z, Z), M),
                add(power(add(X, Y, Z), 2), M));
    }

    @Test
    void test17TwoDifferentPowersAreExpandedRecursively() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(Y, X), multiply(Y, Y),
                        multiply(Z, Z), multiply(Z, M), multiply(M, Z), multiply(M, M)),
                add(power(add(X, Y), 2), power(add(Z, M), 2)));
    }

    @Test
    void test18PositivePowerAndOrdinaryTermCanBeMixed() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(Y, X), multiply(Y, Y), K),
                add(power(add(X, Y), 2), K));
    }

    @Test
    void test19NegativePowerIsNotIncorrectlyDistributed() {
        assertExpanded(add(power(add(X, Y), -1), Z), add(power(add(X, Y), -1), Z));
    }

    @Test
    void test20ZeroPowerBecomesOne() {
        assertExpanded(add(n(1), X), add(power(X, 0), X));
    }

    @Test
    void test21NegatedTermIsRetainedAsAnExpression() {
        assertExpanded(add(X, X.negate(), Y), add(X, X.negate(), Y));
    }

    @Test
    void test22RepeatedTermsRemainMathematicallyRepeated() {
        assertExpanded(add(X, X, Y), add(X, X, Y));
    }

    @Test
    void test23NumericCoefficientsAndSymbolsCanBeMixed() {
        assertExpanded(add(n(7), multiply(n(2), X), multiply(n(3), Y)),
                add(n(7), multiply(n(2), X), multiply(n(3), Y)));
    }

    @Test
    void test24SummationSubexpressionIsExpanded() {
        assertExpanded(add(n(6), X), add(sigma(1, 3, 1, symbol -> symbol), X));
    }

    @Test
    void test25SummationOfSquaresSubexpressionIsExpanded() {
        assertExpanded(add(n(14), Y), add(sigma(1, 3, 1, symbol -> power(symbol, 2)), Y));
    }

    @Test
    void test26SummationOfAffineTermsIsExpanded() {
        assertExpanded(add(n(6), multiply(n(3), X), Y), add(sigma(1, 3, 1, symbol -> add(symbol, X)), Y));
    }

    @Test
    void test27SummationOfSymbolicProductsIsExpanded() {
        assertExpanded(add(multiply(n(6), X), Y), add(sigma(1, 3, 1, symbol -> multiply(symbol, X)), Y));
    }

    @Test
    void test28ProductSubexpressionIsExpanded() {
        assertExpanded(add(n(6), X), add(product(1, 3, 1, symbol -> symbol), X));
    }

    @Test
    void test29SummationAndProductCanAppearTogether() {
        assertExpanded(add(n(12), X), add(sigma(1, 3, 1, symbol -> symbol), product(1, 3, 1, symbol -> symbol), X));
    }

    @Test
    void test30NestedProductOfTwoSumsAndASecondPower() {
        assertExpanded(
                add(multiply(X, Z), multiply(X, M), multiply(Y, Z), multiply(Y, M),
                        multiply(K, K), multiply(K, S), multiply(S, K), multiply(S, S)),
                add(multiply(add(X, Y), add(Z, M)), power(add(K, S), 2)));
    }

    @Test
    void test31OuterProductWithThreeChoicesAndAnAdditionalTerm() {
        assertExpanded(
                add(multiply(X, K), multiply(X, S), multiply(Y, K), multiply(Y, S),
                        multiply(Z, K), multiply(Z, S), M),
                add(multiply(add(X, Y, Z), add(K, S)), M));
    }

    @Test
    void test32NestedDistributionAcrossThreeLevels() {
        assertExpanded(
                add(multiply(X, Z, K), multiply(X, Z, S), multiply(X, M, K), multiply(X, M, S),
                        multiply(Y, Z, K), multiply(Y, Z, S), multiply(Y, M, K), multiply(Y, M, S), M),
                add(multiply(add(X, Y), multiply(add(Z, M), add(K, S))), M));
    }

    @Test
    void test33PowerOfAnExpressionContainingAProduct() {
        assertExpanded(
                add(multiply(X, Z, X, Z), multiply(X, Z, X, M), multiply(X, Z, Y, Z), multiply(X, Z, Y, M),
                        multiply(X, M, X, Z), multiply(X, M, X, M), multiply(X, M, Y, Z), multiply(X, M, Y, M),
                        multiply(Y, Z, X, Z), multiply(Y, Z, X, M), multiply(Y, Z, Y, Z), multiply(Y, Z, Y, M),
                        multiply(Y, M, X, Z), multiply(Y, M, X, M), multiply(Y, M, Y, Z), multiply(Y, M, Y, M), K),
                add(power(multiply(add(X, Y), add(Z, M)), 2), K));
    }

    @Test
    void test34SumOfCubesAndAProductIsExpanded() {
        assertExpanded(add(n(36), multiply(n(2), X), multiply(Y, Z)),
                add(sigma(1, 3, 1, symbol -> power(symbol, 3)), multiply(n(2), X), multiply(Y, Z)));
    }

    @Test
    void test35AProductContainingTwoNestedSumsIsExpanded() {
        assertExpanded(
                add(multiply(X, K), multiply(X, S), multiply(Y, K), multiply(Y, S), Z),
                add(multiply(add(X, Y), add(K, S)), Z));
    }

    @Test
    void test36SingleElementSummationDoesNotBreakTheOuterAddition() {
        assertExpanded(add(X, n(4)), add(sigma(4, 4, 1, symbol -> symbol), X));
    }

    @Test
    void test37ProductWithOneIterationDoesNotBreakTheOuterAddition() {
        assertExpanded(add(X, n(4)), add(product(4, 4, 1, symbol -> symbol), X));
    }

    @Test
    void test38DeeplyNestedPolynomialIsExpanded() {
        assertExpanded(
                add(multiply(X, Z), multiply(X, M), multiply(Y, Z), multiply(Y, M),
                        multiply(K, X), multiply(K, Y), multiply(S, X), multiply(S, Y)),
                add(multiply(add(X, Y), add(Z, M)), multiply(add(K, S), add(X, Y))));
    }

    @Test
    void test39ExpansionOfAComplexSumIsIdempotent() {
        assertIdempotent(add(power(add(X, Y), 3), multiply(add(Z, M), add(K, S)), sigma(1, 3, 1, s -> add(s, X))));
    }

    @Test
    void test40ExpansionOfMixedIteratedAndPolynomialTermsIsIdempotent() {
        assertIdempotent(add(power(add(X, Y, Z), 2), product(1, 3, 1, s -> add(s, X)),
                sigma(1, 4, 1, s -> power(s, 2)), multiply(add(K, S), add(M, X))));
    }
}
