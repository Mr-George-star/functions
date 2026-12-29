package net.george.expand;

import net.george.maths.api.basic.IndependentVariable;
import net.george.maths.api.basic.range.DiscreteRange;
import net.george.maths.api.calculation.SummationExpression;
import net.george.maths.api.value.symbol.SymbolValue;
import org.junit.jupiter.api.Test;

public class SummationExpressionExpandTests extends ExpandTest {
    private static final SymbolValue X = SymbolValue.X;
    private static final SymbolValue Y = SymbolValue.Y;
    private static final SymbolValue Z = SymbolValue.Z;

    @Test
    void test01SumOfOneToThree() {
        assertExpanded(n(6), sigma(1, 3, 1, symbol -> symbol));
    }

    @Test
    void test02SingleElementRange() {
        assertExpanded(n(4), sigma(4, 4, 1, symbol -> symbol));
    }

    @Test
    void test03SingleZeroElementRange() {
        assertExpanded(n(0), sigma(0, 0, 1, symbol -> symbol));
    }

    @Test
    void test04SumOfOneToFive() {
        assertExpanded(n(15), sigma(1, 5, 1, symbol -> symbol));
    }

    @Test
    void test05PositiveStepLargerThanOne() {
        assertExpanded(n(9), sigma(1, 5, 2, symbol -> symbol));
    }

    @Test
    void test06NegativeStepDescendingRange() {
        assertExpanded(n(9), sigma(5, 1, -2, symbol -> symbol));
    }

    @Test
    void test07SymmetricRangeSumsToZero() {
        assertExpanded(n(0), sigma(-2, 2, 1, symbol -> symbol));
    }

    @Test
    void test08SymmetricRangeWithStepTwoSumsToZero() {
        assertExpanded(n(0), sigma(-3, 3, 2, symbol -> symbol));
    }

    @Test
    void test09NegativeAndPositiveValuesCancel() {
        assertExpanded(n(0), sigma(-3, 3, 1, symbol -> symbol));
    }

    @Test
    void test10DescendingRangeWithNegativeEndpoint() {
        assertExpanded(n(3), sigma(3, -1, -2, symbol -> symbol));
    }

    @Test
    void test11SumOfOneToTen() {
        assertExpanded(n(55), sigma(1, 10, 1, symbol -> symbol));
    }

    @Test
    void test12SumOfSquaresOneToThree() {
        assertExpanded(n(14), sigma(1, 3, 1, symbol -> power(symbol, 2)));
    }

    @Test
    void test13SumOfCubesOneToThree() {
        assertExpanded(n(36), sigma(1, 3, 1, symbol -> power(symbol, 3)));
    }

    @Test
    void test14SumOfOnesFromZeroExponent() {
        assertExpanded(n(4), sigma(1, 4, 1, symbol -> power(symbol, 0)));
    }

    @Test
    void test15SumOfTwiceTheIndex() {
        assertExpanded(n(12), sigma(1, 3, 1, symbol -> multiply(n(2), symbol)));
    }

    @Test
    void test16SumOfIndexPlusOne() {
        assertExpanded(n(9), sigma(1, 3, 1, symbol -> add(symbol, n(1))));
    }

    @Test
    void test17SumOfIndexMinusOne() {
        assertExpanded(n(3), sigma(1, 3, 1, symbol -> add(symbol, n(-1))));
    }

    @Test
    void test18SumOfThreeTimesIndexPlusTwo() {
        assertExpanded(n(24), sigma(1, 3, 1, symbol -> add(multiply(n(3), symbol), n(2))));
    }

    @Test
    void test19SumOfIndexTimesExternalSymbol() {
        assertExpanded(multiply(n(6), X), sigma(1, 3, 1, symbol -> multiply(symbol, X)));
    }

    @Test
    void test20SumOfRepeatedExternalSymbol() {
        assertExpanded(multiply(n(4), X), sigma(1, 4, 1, symbol -> X));
    }

    @Test
    void test21SumOfAffineExpressions() {
        assertExpanded(add(n(6), multiply(n(3), X)), sigma(1, 3, 1, symbol -> add(symbol, X)));
    }

    @Test
    void test22SumOfIndexPlusOneTimesExternalSymbol() {
        assertExpanded(multiply(n(9), X), sigma(1, 3, 1, symbol -> multiply(add(symbol, n(1)), X)));
    }

    @Test
    void test23SumOfSquaredIndexTimesExternalSymbol() {
        assertExpanded(multiply(n(14), X), sigma(1, 3, 1, symbol -> multiply(power(symbol, 2), X)));
    }

    @Test
    void test24SumOfSquaredAffineExpressions() {
        assertExpanded(
                add(multiply(n(3), power(X, 2)), multiply(n(6), X), n(5)),
                sigma(0, 2, 1, symbol -> power(add(symbol, X), 2)));
    }

    @Test
    void test25SumOfIndexTimesIndexPlusExternalSymbol() {
        assertExpanded(add(n(13), multiply(n(5), X)),
                sigma(2, 3, 1, symbol -> multiply(symbol, add(symbol, X))));
    }

    @Test
    void test26SumUsingASecondIndependentVariable() {
        SummationExpression expression = SummationExpression.of(
                IndependentVariable.J, DiscreteRange.of(1, 4, 1), symbol -> power(symbol, 2));
        assertExpanded(n(30), expression);
    }

    @Test
    void test27SumUsingAThirdIndependentVariable() {
        SummationExpression expression = SummationExpression.of(
                IndependentVariable.K, DiscreteRange.of(1, 3, 1), symbol -> multiply(n(2), symbol));
        assertExpanded(n(12), expression);
    }

    @Test
    void test28NonUnitStepWithSquaredIndex() {
        assertExpanded(n(35), sigma(1, 5, 2, symbol -> power(symbol, 2)));
    }

    @Test
    void test29SumOfSquaresAcrossNegativeAndPositiveIndices() {
        assertExpanded(n(10), sigma(-2, 2, 1, symbol -> power(symbol, 2)));
    }

    @Test
    void test30OddPowersCancelAcrossSymmetricRange() {
        assertExpanded(n(0), sigma(-2, 2, 1, symbol -> power(symbol, 3)));
    }

    @Test
    void test31SumOfIndexTimesIndexPlusOne() {
        assertExpanded(n(20), sigma(1, 3, 1, symbol -> multiply(symbol, add(symbol, n(1)))));
    }

    @Test
    void test32SumOfTwoSymbolicTermsPerIteration() {
        assertExpanded(add(multiply(n(6), X), multiply(n(3), Y)),
                sigma(1, 3, 1, symbol -> add(multiply(symbol, X), Y)));
    }

    @Test
    void test33SumOfTwoAffineTermsPerIteration() {
        assertExpanded(add(n(6), multiply(n(2), X), multiply(n(2), Y)),
                sigma(1, 2, 1, symbol -> add(add(symbol, X), add(symbol, Y))));
    }

    @Test
    void test34SumOfSquaredIndexPlusExternalSymbol() {
        assertExpanded(
                add(multiply(n(2), power(X, 2)), multiply(n(6), X), n(5)),
                sigma(1, 2, 1, symbol -> power(add(symbol, X), 2)));
    }

    @Test
    void test35SumOfSquaresPlusAnExternalSymbol() {
        assertExpanded(add(n(14), multiply(n(3), X)),
                sigma(1, 3, 1, symbol -> add(power(symbol, 2), X)));
    }

    @Test
    void test36SumOfQuadraticExpressionValues() {
        assertExpanded(n(29), sigma(1, 3, 1, symbol -> power(add(symbol, n(1)), 2)));
    }

    @Test
    void test37DescendingSumOfSymbolicTerms() {
        assertExpanded(multiply(n(3), X), sigma(3, -1, -2, symbol -> multiply(symbol, X)));
    }

    @Test
    void test38SumWithAZeroTermInsideTheRange() {
        assertExpanded(n(0), sigma(-1, 1, 1, symbol -> multiply(symbol, X)));
    }

    @Test
    void test39ComplexSummationExpansionIsIdempotent() {
        assertIdempotent(sigma(1, 4, 1,
                symbol -> add(power(add(symbol, X), 2), multiply(symbol, Y), power(Z, 2))));
    }

    @Test
    void test40NestedPolynomialSummationExpansionIsIdempotent() {
        assertIdempotent(sigma(-2, 2, 1,
                symbol -> multiply(add(symbol, X), add(symbol, Y), add(symbol, Z))));
    }
}
