package net.george.expand;

import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.value.symbol.SymbolValue;
import org.junit.jupiter.api.Test;

public class MultiplyExpressionExpandTests extends ExpandTest {
    private static final SymbolValue X = SymbolValue.X;
    private static final SymbolValue Y = SymbolValue.Y;
    private static final SymbolValue Z = SymbolValue.Z;
    private static final SymbolValue M = SymbolValue.M;
    private static final SymbolValue K = SymbolValue.K;
    private static final SymbolValue S = SymbolValue.S;

    @Test
    void test01TwoSymbolsRemainAProduct() {
        assertExpanded(multiply(X, Y), multiply(X, Y));
    }

    @Test
    void test02NumericFactorsAreMultiplied() {
        assertExpanded(n(6), multiply(n(2), n(3)));
    }

    @Test
    void test03RightNestedProductIsFlattened() {
        assertExpanded(multiply(X, Y, Z), multiply(X, multiply(Y, Z)));
    }

    @Test
    void test04LeftNestedProductIsFlattened() {
        assertExpanded(multiply(X, Y, Z), multiply(multiply(X, Y), Z));
    }

    @Test
    void test05BothSidesMayContainNestedProducts() {
        assertExpanded(multiply(X, Y, Z, M), multiply(multiply(X, Y), multiply(Z, M)));
    }

    @Test
    void test06DeeplyNestedProductIsFlattened() {
        assertExpanded(multiply(X, Y, Z, M, K), multiply(X, multiply(Y, multiply(Z, multiply(M, K)))));
    }

    @Test
    void test07OneAdditiveFactorIsDistributed() {
        assertExpanded(add(multiply(X, Y), multiply(X, Z)), multiply(X, add(Y, Z)));
    }

    @Test
    void test08AdditiveFactorOnTheLeftIsDistributed() {
        assertExpanded(add(multiply(X, Z), multiply(Y, Z)), multiply(add(X, Y), Z));
    }

    @Test
    void test09TwoBinomialFactorsProduceFourTerms() {
        assertExpanded(
                add(multiply(X, Z), multiply(X, M), multiply(Y, Z), multiply(Y, M)),
                multiply(add(X, Y), add(Z, M)));
    }

    @Test
    void test10ThreeBinomialFactorsProduceEightTerms() {
        assertExpanded(
                add(multiply(X, Z, K), multiply(X, Z, S), multiply(X, M, K), multiply(X, M, S),
                        multiply(Y, Z, K), multiply(Y, Z, S), multiply(Y, M, K), multiply(Y, M, S)),
                multiply(add(X, Y), add(Z, M), add(K, S)));
    }

    @Test
    void test11AThreeTermSumIsDistributedAcrossAProduct() {
        assertExpanded(add(multiply(X, Z), multiply(Y, Z), multiply(M, Z)), multiply(add(X, Y, M), Z));
    }

    @Test
    void test12NestedAdditionInsideAProductIsExpanded() {
        assertExpanded(
                add(multiply(X, Y), multiply(X, Z), multiply(X, M)),
                multiply(X, add(Y, add(Z, M))));
    }

    @Test
    void test13NestedProductAndAdditionAreBothExpanded() {
        assertExpanded(
                add(multiply(X, Z, K), multiply(X, Z, S), multiply(Y, Z, K), multiply(Y, Z, S)),
                multiply(multiply(add(X, Y), Z), add(K, S)));
    }

    @Test
    void test14TwoNestedBinomialsInsideAThreeFactorProduct() {
        assertExpanded(
                add(multiply(X, Y, M), multiply(X, Y, K), multiply(X, Z, M), multiply(X, Z, K)),
                multiply(X, add(Y, Z), add(M, K)));
    }

    @Test
    void test15SquareOfAnAdditiveFactorIsDistributed() {
        assertExpanded(
                add(multiply(X, X, Z), multiply(X, Y, Z), multiply(Y, X, Z), multiply(Y, Y, Z)),
                multiply(power(add(X, Y), 2), Z));
    }

    @Test
    void test16PositivePowerFactorIsExpandedRecursively() {
        assertExpanded(multiply(X, X, X, Y), multiply(power(X, 3), Y));
    }

    @Test
    void test17NegativePowerFactorIsNotDistributedIncorrectly() {
        assertExpanded(multiply(power(X, -1), Y), multiply(power(X, -1), Y));
    }

    @Test
    void test18ZeroExponentFactorBecomesOne() {
        assertExpanded(Y, multiply(power(X, 0), Y));
    }

    @Test
    void test19NumericCoefficientIsDistributedAcrossTwoTerms() {
        assertExpanded(add(multiply(n(3), X), multiply(n(3), Y)), multiply(n(3), add(X, Y)));
    }

    @Test
    void test20NegativeCoefficientIsDistributedAcrossTwoTerms() {
        assertExpanded(add(multiply(n(-1), X), multiply(n(-1), Y)), multiply(n(-1), add(X, Y)));
    }

    @Test
    void test21ZeroSumFactorMakesTheWholeProductZero() {
        assertExpanded(n(0), MultiplyExpression.of(java.util.List.of(X, add(n(2), n(-2)))));
    }

    @Test
    void test22AProductOfSumsWithRepeatedTermsKeepsMultiplicity() {
        assertExpanded(
                add(multiply(X, X), multiply(X, Y), multiply(Y, X), multiply(Y, Y)),
                multiply(add(X, Y), add(X, Y)));
    }

    @Test
    void test23AProductContainingASquareOfATrinomialIsExpanded() {
        assertExpanded(
                add(multiply(X, X, Z), multiply(X, Y, Z), multiply(X, Z, Z),
                        multiply(Y, X, Z), multiply(Y, Y, Z), multiply(Y, Z, Z),
                        multiply(Z, X, Z), multiply(Z, Y, Z), multiply(Z, Z, Z)),
                multiply(power(add(X, Y, Z), 2), Z));
    }

    @Test
    void test24AProductContainingNestedPowersIsExpanded() {
        assertExpanded(
                add(multiply(X, Y, Y), multiply(X, Y, Z), multiply(X, Z, Y), multiply(X, Z, Z)),
                multiply(X, power(add(Y, Z), 2)));
    }

    @Test
    void test25SummationFactorIsEvaluatedBeforeMultiplication() {
        assertExpanded(multiply(n(6), X), multiply(sigma(1, 3, 1, symbol -> symbol), X));
    }

    @Test
    void test26ProductFactorIsEvaluatedBeforeMultiplication() {
        assertExpanded(multiply(n(6), X), multiply(product(1, 3, 1, symbol -> symbol), X));
    }

    @Test
    void test27SymbolicSummationFactorCanBeDistributed() {
        assertExpanded(
                add(multiply(n(6), X, Y), multiply(n(6), X)),
                multiply(sigma(1, 3, 1, symbol -> multiply(symbol, X)), add(Y, n(1))));
    }

    @Test
    void test28IteratedExpressionAndBinomialAreBothExpanded() {
        assertExpanded(
                add(multiply(n(6), X), multiply(n(6), Y)),
                multiply(sigma(1, 3, 1, symbol -> symbol), add(X, Y)));
    }

    @Test
    void test29ProductOfAnAffineFactorAndASymbolIsExpanded() {
        assertExpanded(add(multiply(X, Y), multiply(n(2), Y)), multiply(add(X, n(2)), Y));
    }

    @Test
    void test30ProductOfTwoAffineFactorsIsExpanded() {
        assertExpanded(
                add(multiply(X, Y), multiply(X, n(2)), multiply(n(3), Y), n(6)),
                multiply(add(X, n(3)), add(Y, n(2))));
    }

    @Test
    void test31FourFactorsWithTwoAdditiveChoicesAreExpanded() {
        assertExpanded(
                add(multiply(X, Z, K, M), multiply(X, Z, K, S), multiply(X, Z, Y, M), multiply(X, Z, Y, S),
                        multiply(X, M, K, M), multiply(X, M, K, S), multiply(X, M, Y, M), multiply(X, M, Y, S)),
                multiply(X, add(Z, M), add(K, Y), add(M, S)));
    }

    @Test
    void test32ProductWithAnExpandedPowerAndAnotherBinomial() {
        assertExpanded(
                add(multiply(X, X, K), multiply(X, X, S), multiply(X, Y, K), multiply(X, Y, S),
                        multiply(Y, X, K), multiply(Y, X, S), multiply(Y, Y, K), multiply(Y, Y, S)),
                multiply(power(add(X, Y), 2), add(K, S)));
    }

    @Test
    void test33NestedProductOfThreeAdditiveExpressions() {
        assertExpanded(
                add(multiply(X, Z, K), multiply(X, Z, M), multiply(X, S, K), multiply(X, S, M),
                        multiply(Y, Z, K), multiply(Y, Z, M), multiply(Y, S, K), multiply(Y, S, M)),
                multiply(multiply(add(X, Y), add(Z, S)), add(K, M)));
    }

    @Test
    void test34AProductOfARepeatedBinomialIsExpanded() {
        assertExpanded(
                add(multiply(X, X, X), multiply(X, X, Y), multiply(X, Y, X), multiply(X, Y, Y),
                        multiply(Y, X, X), multiply(Y, X, Y), multiply(Y, Y, X), multiply(Y, Y, Y)),
                multiply(add(X, Y), add(X, Y), add(X, Y)));
    }

    @Test
    void test35AProductContainingASymbolicPowerOfTheSumIsExpanded() {
        assertExpanded(
                add(multiply(X, X, Z), multiply(X, Y, Z), multiply(Y, X, Z), multiply(Y, Y, Z)),
                multiply(power(add(X, Y), 2), Z));
    }

    @Test
    void test36AProductWithAnInnerZeroPowerIsReduced() {
        assertExpanded(multiply(X, Y), multiply(X, power(Z, 0), Y));
    }

    @Test
    void test37AProductWithSeveralNumericFactorsIsCombined() {
        assertExpanded(multiply(n(30), X, Y), multiply(n(2), n(3), n(5), X, Y));
    }

    @Test
    void test38AProductWithADeeplyNestedSumIsExpanded() {
        assertExpanded(
                add(multiply(X, K), multiply(X, M), multiply(X, S),
                        multiply(Y, K), multiply(Y, M), multiply(Y, S)),
                multiply(add(X, Y), add(K, add(M, S))));
    }

    @Test
    void test39ComplexProductExpansionIsIdempotent() {
        assertIdempotent(multiply(power(add(X, Y), 3), add(Z, M), add(K, S)));
    }

    @Test
    void test40MixedIteratedAndPolynomialProductExpansionIsIdempotent() {
        assertIdempotent(multiply(sigma(1, 4, 1, symbol -> add(symbol, X)),
                product(1, 3, 1, symbol -> add(symbol, Y)), power(add(Z, M), 2)));
    }
}
