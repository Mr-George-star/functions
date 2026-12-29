package net.george.expand;

import net.george.maths.api.basic.IndependentVariable;
import net.george.maths.api.basic.range.DiscreteRange;
import net.george.maths.api.calculation.ProductExpression;
import net.george.maths.api.value.symbol.SymbolValue;
import org.junit.jupiter.api.Test;

public class ProductExpressionExpandTests extends ExpandTest {
    private static final SymbolValue X = SymbolValue.X;
    private static final SymbolValue Y = SymbolValue.Y;
    private static final SymbolValue Z = SymbolValue.Z;

    @Test
    void test01ProductOfOneToThree() {
        assertExpanded(n(6), product(1, 3, 1, symbol -> symbol));
    }

    @Test
    void test02SingleElementRange() {
        assertExpanded(n(4), product(4, 4, 1, symbol -> symbol));
    }

    @Test
    void test03SingleZeroElementRange() {
        assertExpanded(n(0), product(0, 0, 1, symbol -> symbol));
    }

    @Test
    void test04ProductOfOneToFive() {
        assertExpanded(n(120), product(1, 5, 1, symbol -> symbol));
    }

    @Test
    void test05PositiveStepLargerThanOne() {
        assertExpanded(n(15), product(1, 5, 2, symbol -> symbol));
    }

    @Test
    void test06NegativeStepDescendingRange() {
        assertExpanded(n(15), product(5, 1, -2, symbol -> symbol));
    }

    @Test
    void test07SymmetricRangeContainingZero() {
        assertExpanded(n(0), product(-2, 2, 1, symbol -> symbol));
    }

    @Test
    void test08ProductOfTwoNegativeValuesWithStepTwo() {
        assertExpanded(n(8), product(-4, -2, 2, symbol -> symbol));
    }

    @Test
    void test09ProductOfNegativeAndPositiveValues() {
        assertExpanded(n(9), product(-3, 3, 2, symbol -> symbol));
    }

    @Test
    void test10ProductOfConstantTwoThreeTimes() {
        assertExpanded(n(8), product(1, 3, 1, symbol -> n(2)));
    }

    @Test
    void test11ProductOfNegativeConstantThreeTimes() {
        assertExpanded(n(-8), product(1, 3, 1, symbol -> n(-2)));
    }

    @Test
    void test12ProductOfSquaresOneToThree() {
        assertExpanded(n(36), product(1, 3, 1, symbol -> power(symbol, 2)));
    }

    @Test
    void test13ProductOfCubesOneToThree() {
        assertExpanded(n(216), product(1, 3, 1, symbol -> power(symbol, 3)));
    }

    @Test
    void test14ProductOfIndexPlusOne() {
        assertExpanded(n(24), product(1, 3, 1, symbol -> add(symbol, n(1))));
    }

    @Test
    void test15ProductOfIndexMinusOneContainsZero() {
        assertExpanded(n(0), product(1, 3, 1, symbol -> add(symbol, n(-1))));
    }

    @Test
    void test16ProductOfTwiceTheIndex() {
        assertExpanded(n(48), product(1, 3, 1, symbol -> multiply(n(2), symbol)));
    }

    @Test
    void test17ProductOfIndexTimesExternalSymbol() {
        assertExpanded(multiply(n(6), power(X, 3)), product(1, 3, 1, symbol -> multiply(symbol, X)));
    }

    @Test
    void test18ProductOfRepeatedExternalSymbol() {
        assertExpanded(power(X, 3), product(1, 3, 1, symbol -> X));
    }

    @Test
    void test19ProductOfTwoAffineFactors() {
        assertExpanded(
                add(power(X, 2), multiply(n(3), X), n(2)),
                product(1, 2, 1, symbol -> add(symbol, X)));
    }

    @Test
    void test20ProductOfIndexPlusOneTimesExternalSymbol() {
        assertExpanded(multiply(n(6), power(X, 2)),
                product(1, 2, 1, symbol -> multiply(add(symbol, n(1)), X)));
    }

    @Test
    void test21ProductOfIndexSquaredPlusOne() {
        assertExpanded(n(10), product(1, 2, 1, symbol -> add(power(symbol, 2), n(1))));
    }

    @Test
    void test22ProductOfIndexSquaredTimesExternalSymbol() {
        assertExpanded(multiply(n(4), power(X, 2)),
                product(1, 2, 1, symbol -> multiply(power(symbol, 2), X)));
    }

    @Test
    void test23ProductOfSquaredAffineFactors() {
        assertExpanded(
                add(power(X, 4), multiply(n(6), power(X, 3)), multiply(n(13), power(X, 2)),
                        multiply(n(12), X), n(4)),
                product(1, 2, 1, symbol -> power(add(symbol, X), 2)));
    }

    @Test
    void test24ProductOfThreeAffineFactors() {
        assertExpanded(
                add(power(X, 3), multiply(n(6), power(X, 2)), multiply(n(11), X), n(6)),
                product(1, 3, 1, symbol -> add(symbol, X)));
    }

    @Test
    void test25ProductOfIndexTimesItsAffineSuccessor() {
        assertExpanded(
                add(multiply(n(2), power(X, 2)), multiply(n(6), X), n(4)),
                product(1, 2, 1, symbol -> multiply(symbol, add(symbol, X))));
    }

    @Test
    void test26ProductOfAffineExpressionsWithTwoExternalSymbols() {
        assertExpanded(
                add(power(X, 2), multiply(n(2), X, Y), power(Y, 2), multiply(n(3), X), multiply(n(3), Y), n(2)),
                product(1, 2, 1, symbol -> add(symbol, X, Y)));
    }

    @Test
    void test27ProductOfIndexPlusTwo() {
        assertExpanded(n(60), product(1, 3, 1, symbol -> add(symbol, n(2))));
    }

    @Test
    void test28ProductOfTwiceIndexTimesExternalSymbol() {
        assertExpanded(multiply(n(48), power(X, 3)),
                product(1, 3, 1, symbol -> multiply(n(2), symbol, X)));
    }

    @Test
    void test29ProductUsingASecondIndependentVariable() {
        ProductExpression expression = ProductExpression.of(
                IndependentVariable.J, DiscreteRange.of(1, 4, 1), symbol -> symbol);
        assertExpanded(n(24), expression);
    }

    @Test
    void test30ProductUsingAThirdIndependentVariable() {
        ProductExpression expression = ProductExpression.of(
                IndependentVariable.K, DiscreteRange.of(1, 3, 1), symbol -> power(symbol, 2));
        assertExpanded(n(36), expression);
    }

    @Test
    void test31NonUnitStepWithSquaredIndex() {
        assertExpanded(n(225), product(1, 5, 2, symbol -> power(symbol, 2)));
    }

    @Test
    void test32DescendingProductOfIndexPlusOne() {
        assertExpanded(n(24), product(3, 1, -1, symbol -> add(symbol, n(1))));
    }

    @Test
    void test33ProductOfAnEvenNumberOfNegativeFactors() {
        assertExpanded(n(24), product(-4, -1, 1, symbol -> symbol));
    }

    @Test
    void test34ProductOfAnOddNumberOfNegativeFactors() {
        assertExpanded(n(-6), product(-3, -1, 1, symbol -> symbol));
    }

    @Test
    void test35ProductOfIndexSquaredPlusExternalSymbol() {
        assertExpanded(
                add(power(X, 2), multiply(n(5), X), n(4)),
                product(1, 2, 1, symbol -> add(power(symbol, 2), X)));
    }

    @Test
    void test36ProductOfAConstantPlusIndexTimesExternalSymbol() {
        assertExpanded(multiply(n(24), power(X, 3)),
                product(1, 3, 1, symbol -> multiply(add(symbol, n(1)), X)));
    }

    @Test
    void test37ProductContainingAZeroExponent() {
        assertExpanded(n(6), product(1, 3, 1, symbol -> multiply(power(symbol, 0), symbol)));
    }

    @Test
    void test38ProductContainingANestedPower() {
        assertExpanded(n(576), product(1, 4, 1, symbol -> power(symbol, 2)));
    }

    @Test
    void test39ComplexProductExpansionIsIdempotent() {
        assertIdempotent(product(1, 3, 1,
                symbol -> multiply(add(symbol, X), add(symbol, Y), add(symbol, Z))));
    }

    @Test
    void test40NestedPolynomialProductExpansionIsIdempotent() {
        assertIdempotent(product(-1, 1, 2,
                symbol -> power(add(symbol, X, Y), 2)));
    }
}
