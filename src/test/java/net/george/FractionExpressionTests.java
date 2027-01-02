package net.george;

import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.FractionExpression;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.value.symbol.SymbolValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for FractionExpression.
 * <p>
 * The class deliberately tests the current expression semantics: a fraction remains an
 * expression node, while its numerator and denominator are recursively evaluated,
 * simplified, or expanded.
 */
class FractionExpressionTests {
    private static final SymbolValue X = SymbolValue.X;
    private static final SymbolValue Y = SymbolValue.Y;
    private static final SymbolValue Z = SymbolValue.Z;

    private static MathValue<?> n(long value) {
        return MathValue.wrap(value);
    }

    private static FractionExpression f(Expression numerator, Expression denominator) {
        return FractionExpression.of(numerator, denominator);
    }

    private static void assertFraction(Expression expectedNumerator,
                                       Expression expectedDenominator,
                                       Expression actual) {
        FractionExpression fraction = assertInstanceOf(FractionExpression.class, actual);
        assertEquals(expectedNumerator, fraction.getNumerator());
        assertEquals(expectedDenominator, fraction.getDenominator());
    }

    // -------------------------------------------------------------------------
    // Construction, accessors, signs, equality, and reciprocal behaviour (1-26)
    // -------------------------------------------------------------------------

    @Test
    void test01ZeroDenominatorIsRejected() {
        assertThrows(ArithmeticException.class, () -> f(n(1), n(0)));
    }

    @Test
    void test02DenominatorThatSimplifiesToZeroIsRejected() {
        assertThrows(ArithmeticException.class, () -> f(n(1), AddExpression.of(n(4), n(-4))));
    }

    @Test
    void test03MoreComplexZeroDenominatorIsRejected() {
        Expression denominator = MultiplyExpression.of(n(7), AddExpression.of(n(3), n(-3)));
        assertThrows(ArithmeticException.class, () -> f(X, denominator));
    }

    @Test
    void test04NegativeDenominatorMovesItsSignToNumerator() {
        assertEquals(f(n(-2), n(3)), f(n(2), n(-3)));
    }

    @Test
    void test05TwoNegativePartsProduceAPositiveFraction() {
        assertEquals(f(n(2), n(3)), f(n(-2), n(-3)));
    }

    @Test
    void test06ZeroNumeratorIsAllowed() {
        FractionExpression fraction = f(n(0), n(5));
        assertEquals(n(0), fraction.getNumerator());
        assertEquals(n(5), fraction.getDenominator());
    }

    @Test
    void test07PositiveDenominatorIsNotChanged() {
        FractionExpression fraction = f(X, n(7));
        assertEquals(n(7), fraction.getDenominator());
        assertEquals(X, fraction.getNumerator());
    }

    @Test
    void test08StaticReciprocalCreatesOneOverExpression() {
        assertEquals(f(n(1), X), FractionExpression.reciprocal(X));
    }

    @Test
    void test09NumeratorGetterReturnsOriginalNumerator() {
        Expression numerator = AddExpression.of(X, Y);
        assertEquals(numerator, f(numerator, Z).getNumerator());
    }

    @Test
    void test10DenominatorGetterReturnsNormalizedDenominator() {
        FractionExpression fraction = f(X, n(-5));
        assertEquals(n(5), fraction.getDenominator());
    }

    @Test
    void test11EqualFractionsHaveEqualValues() {
        FractionExpression first = f(X, Y);
        FractionExpression second = f(X, Y);
        assertEquals(first, second);
    }

    @Test
    void test12FractionsWithDifferentNumeratorsAreNotEqual() {
        assertNotEquals(f(X, Y), f(Z, Y));
    }

    @Test
    void test13FractionsWithDifferentDenominatorsAreNotEqual() {
        assertNotEquals(f(X, Y), f(X, Z));
    }

    @Test
    void test14FractionWithEqualNumeratorAndDenominatorSimplifiesToOne() {
        assertEquals(MathValue.ONE, f(n(5), n(5)).simplify());
    }

    @Test
    void test15EqualFractionsHaveEqualHashCodes() {
        FractionExpression first = f(X, Y);
        FractionExpression second = f(X, Y);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void test16ToStringContainsNumeratorAndDenominator() {
        assertEquals("Symbol(x) / Symbol(y)", f(X, Y).toString());
    }

    @Test
    void test17PositiveFractionHasPositiveSign() {
        assertEquals(Sign.POSITIVE, f(n(2), n(3)).getSign());
    }

    @Test
    void test18NegativeFractionHasNegativeSign() {
        assertEquals(Sign.NEGATIVE, f(n(-2), n(3)).getSign());
    }

    @Test
    void test19ZeroNumeratorGivesZeroSign() {
        assertEquals(Sign.ZERO, f(n(0), n(3)).getSign());
    }

    @Test
    void test20UnknownNumeratorGivesUnknownSign() {
        assertEquals(Sign.UNKNOWN, f(X, n(3)).getSign());
    }

    @Test
    void test21UnknownDenominatorGivesUnknownSign() {
        assertEquals(Sign.UNKNOWN, f(n(3), X).getSign());
    }

    @Test
    void test22ZeroFractionReportsIsZero() {
        assertTrue(f(n(0), n(9)).isZero());
    }

    @Test
    void test23NonzeroFractionDoesNotReportIsZero() {
        assertFalse(f(n(1), n(9)).isZero());
    }

    @Test
    void test24ReciprocalOfZeroNumeratorIsRejected() {
        assertThrows(ArithmeticException.class, () -> f(n(0), n(5)).reciprocal());
    }

    @Test
    void test25ReciprocalOfOneReturnsTheDenominator() {
        assertEquals(Y, f(n(1), Y).reciprocal());
    }

    @Test
    void test26ReciprocalSwapsNumeratorAndDenominator() {
        assertEquals(f(Y, X), f(X, Y).reciprocal());
    }

    // -------------------------------------------------------------------------
    // simplify() (27-44)
    // -------------------------------------------------------------------------

    @Test
    void test27SimplifyingNumericFractionPreservesItsFractionForm() {
        assertEquals(f(n(2), n(3)), f(n(2), n(3)).simplify());
    }

    @Test
    void test28SimplifyingZeroNumeratorPreservesZeroFraction() {
        assertEquals(f(n(0), n(7)), f(n(0), n(7)).simplify());
    }

    @Test
    void test29NumeratorIsSimplifiedRecursively() {
        Expression numerator = AddExpression.of(n(2), n(3));
        assertEquals(f(n(5), Y), f(numerator, Y).simplify());
    }

    @Test
    void test30DenominatorIsSimplifiedRecursively() {
        Expression denominator = AddExpression.of(n(2), n(3));
        assertEquals(f(X, n(5)), f(X, denominator).simplify());
    }

    @Test
    void test31NumericProductInNumeratorIsSimplified() {
        Expression numerator = MultiplyExpression.of(n(3), n(4));
        assertEquals(f(n(12), Y), f(numerator, Y).simplify());
    }

    @Test
    void test32NumericProductInDenominatorIsSimplified() {
        Expression denominator = MultiplyExpression.of(n(3), n(4));
        assertEquals(f(X, n(12)), f(X, denominator).simplify());
    }

    @Test
    void test33NestedProductsInNumeratorAreSimplified() {
        Expression numerator = MultiplyExpression.of(n(2), MultiplyExpression.of(n(3), n(5)));
        assertEquals(f(n(30), Y), f(numerator, Y).simplify());
    }

    @Test
    void test34NestedProductsInDenominatorAreSimplified() {
        Expression denominator = MultiplyExpression.of(n(2), MultiplyExpression.of(n(3), n(5)));
        assertEquals(f(X, n(30)), f(X, denominator).simplify());
    }

    @Test
    void test35LikeTermsInNumeratorAreSimplified() {
        Expression numerator = AddExpression.of(X, X);
        assertEquals(f(numerator.simplify(), Y), f(numerator, Y).simplify());
    }

    @Test
    void test36LikeTermsInDenominatorAreSimplified() {
        Expression denominator = AddExpression.of(Y, Y);
        assertEquals(f(X, denominator.simplify()), f(X, denominator).simplify());
    }

    @Test
    void test37NestedFractionInNumeratorIsSimplifiedRecursively() {
        Expression numerator = f(n(1), n(2));
        assertEquals(f(numerator.simplify(), Y), f(numerator, Y).simplify());
    }

    @Test
    void test38NestedFractionInDenominatorIsSimplifiedRecursively() {
        Expression denominator = f(n(2), n(3));
        assertEquals(f(X, denominator.simplify()), f(X, denominator).simplify());
    }

    @Test
    void test39NegativeDenominatorCreatedDuringSimplificationIsNormalized() {
        Expression denominator = AddExpression.of(n(-2), n(-3));
        assertEquals(f(X.negate(), n(5)), f(X, denominator).simplify());
    }

    @Test
    void test40NegativeNumeratorRemainsNegativeAfterSimplification() {
        assertEquals(f(n(-8), n(3)), f(n(-8), n(3)).simplify());
    }

    @Test
    void test41NumeratorThatSimplifiesToZeroRemainsAValidFraction() {
        Expression numerator = AddExpression.of(n(6), n(-6));
        assertEquals(f(n(0), n(4)), f(numerator, n(4)).simplify());
    }

    @Test
    void test42ArithmeticDenominatorIsReducedBeforeConstruction() {
        Expression denominator = AddExpression.of(n(10), n(-4));
        assertEquals(f(X, n(6)), f(X, denominator).simplify());
    }

    @Test
    void test43SimplifyingANumericFractionIsIdempotent() {
        Expression once = f(n(5), n(8)).simplify();
        assertEquals(once, once.simplify());
    }

    @Test
    void test44SimplifyingASymbolicFractionIsIdempotent() {
        Expression once = f(AddExpression.of(X, Y), MultiplyExpression.of(Y, Z)).simplify();
        assertEquals(once, once.simplify());
    }

    // -------------------------------------------------------------------------
    // evaluate(Context) (45-62)
    // -------------------------------------------------------------------------

    @Test
    void test45EvaluationWithEmptyContextPreservesFraction() {
        assertEquals(f(X, Y), f(X, Y).evaluate(Context.create()));
    }

    @Test
    void test46EvaluationSubstitutesNumerator() {
        Context context = Context.create().set(X, n(7));
        assertEquals(f(n(7), Y), f(X, Y).evaluate(context));
    }

    @Test
    void test47EvaluationSubstitutesDenominator() {
        Context context = Context.create().set(Y, n(7));
        assertEquals(f(X, n(7)), f(X, Y).evaluate(context));
    }

    @Test
    void test48EvaluationSubstitutesBothParts() {
        Context context = Context.create().set(X, n(2)).set(Y, n(5));
        assertEquals(f(n(2), n(5)), f(X, Y).evaluate(context));
    }

    @Test
    void test49EvaluationEvaluatesAdditionInNumerator() {
        Context context = Context.create().set(X, n(2)).set(Y, n(3));
        assertEquals(f(n(5), Z), f(AddExpression.of(X, Y), Z).evaluate(context));
    }

    @Test
    void test50EvaluationEvaluatesAdditionInDenominator() {
        Context context = Context.create().set(X, n(2)).set(Y, n(3));
        assertEquals(f(Z, n(5)), f(Z, AddExpression.of(X, Y)).evaluate(context));
    }

    @Test
    void test51EvaluationEvaluatesProductInNumerator() {
        Context context = Context.create().set(X, n(3)).set(Y, n(4));
        assertEquals(f(n(12), Z), f(MultiplyExpression.of(X, Y), Z).evaluate(context));
    }

    @Test
    void test52EvaluationEvaluatesProductInDenominator() {
        Context context = Context.create().set(X, n(3)).set(Y, n(4));
        assertEquals(f(Z, n(12)), f(Z, MultiplyExpression.of(X, Y)).evaluate(context));
    }

    @Test
    void test53EvaluationMayTurnNumeratorIntoZero() {
        Context context = Context.create().set(X, n(0));
        assertEquals(f(n(0), Y), f(X, Y).evaluate(context));
    }

    @Test
    void test54EvaluationThatTurnsDenominatorIntoZeroIsRejected() {
        Context context = Context.create().set(Y, n(0));
        assertThrows(ArithmeticException.class, () -> f(X, Y).evaluate(context));
    }

    @Test
    void test55EvaluationRejectsDenominatorThatBecomesZeroAfterArithmetic() {
        Context context = Context.create().set(X, n(4)).set(Y, n(-4));
        Expression denominator = AddExpression.of(X, Y);
        assertThrows(ArithmeticException.class, () -> f(n(1), denominator).evaluate(context));
    }

    @Test
    void test56EvaluationNormalizesANegativeEvaluatedDenominator() {
        Context context = Context.create().set(Y, n(-3));
        assertEquals(f(n(-2), n(3)), f(n(2), Y).evaluate(context));
    }

    @Test
    void test57UnboundSymbolsRemainInTheEvaluatedFraction() {
        Context context = Context.create().set(X, n(2));
        assertEquals(f(n(2), Y), f(X, Y).evaluate(context));
    }

    @Test
    void test58PartiallyEvaluatedCompoundExpressionsRetainUnboundSymbols() {
        Context context = Context.create().set(X, n(2));
        Expression numerator = AddExpression.of(X, Y);
        Expression expectedNumerator = numerator.evaluate(context);
        assertFraction(expectedNumerator, Z, f(numerator, Z).evaluate(context));
    }

    @Test
    void test59NestedFractionInNumeratorIsEvaluated() {
        Context context = Context.create().set(X, n(2)).set(Y, n(3));
        Expression numerator = f(X, Y);
        assertEquals(f(f(n(2), n(3)), Z), f(numerator, Z).evaluate(context));
    }

    @Test
    void test60NestedFractionInDenominatorIsEvaluated() {
        Context context = Context.create().set(X, n(2)).set(Y, n(3));
        Expression denominator = f(X, Y);
        assertEquals(f(Z, f(n(2), n(3))), f(Z, denominator).evaluate(context));
    }

    @Test
    void test61PowerInNumeratorIsEvaluated() {
        Context context = Context.create().set(X, n(3));
        assertEquals(f(n(9), Y), f(PowerExpression.of(X, n(2)), Y).evaluate(context));
    }

    @Test
    void test62PowerInDenominatorIsEvaluated() {
        Context context = Context.create().set(Y, n(3));
        assertEquals(f(X, n(9)), f(X, PowerExpression.of(Y, n(2))).evaluate(context));
    }

    // -------------------------------------------------------------------------
    // expand() (63-80)
    // -------------------------------------------------------------------------

    @Test
    void test63ExpandingNumericFractionPreservesItsValueAndShape() {
        assertEquals(f(n(2), n(3)), f(n(2), n(3)).expand());
    }

    @Test
    void test64NumericPowerInNumeratorIsExpanded() {
        Expression numerator = PowerExpression.of(n(3), n(2));
        assertFraction(n(9), Y, f(numerator, Y).expand());
    }

    @Test
    void test65NumericPowerInDenominatorIsExpanded() {
        Expression denominator = PowerExpression.of(n(2), n(3));
        assertFraction(X, n(8), f(X, denominator).expand());
    }

    @Test
    void test66BinomialPowerInNumeratorIsExpanded() {
        Expression numerator = PowerExpression.of(AddExpression.of(X, Y), n(2));
        Expression expected = AddExpression.of(
                MultiplyExpression.of(X, X),
                MultiplyExpression.of(X, Y),
                MultiplyExpression.of(Y, X),
                MultiplyExpression.of(Y, Y)
        );
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(numerator, Z).expand());
        assertEquals(expected.simplify(), expanded.getNumerator().simplify());
        assertEquals(Z, expanded.getDenominator());
    }

    @Test
    void test67BinomialPowerInDenominatorIsExpanded() {
        Expression denominator = PowerExpression.of(AddExpression.of(X, Y), n(2));
        Expression expected = AddExpression.of(
                MultiplyExpression.of(X, X),
                MultiplyExpression.of(X, Y),
                MultiplyExpression.of(Y, X),
                MultiplyExpression.of(Y, Y)
        );
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(Z, denominator).expand());
        assertEquals(Z, expanded.getNumerator());
        assertEquals(expected.simplify(), expanded.getDenominator().simplify());
    }

    @Test
    void test68ProductContainingASumInNumeratorIsDistributed() {
        Expression numerator = MultiplyExpression.of(AddExpression.of(X, Y), Z);
        Expression expected = AddExpression.of(
                MultiplyExpression.of(X, Z),
                MultiplyExpression.of(Y, Z)
        );
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(numerator, n(5)).expand());
        assertEquals(expected.simplify(), expanded.getNumerator().simplify());
    }

    @Test
    void test69ProductContainingASumInDenominatorIsDistributed() {
        Expression denominator = MultiplyExpression.of(AddExpression.of(X, Y), Z);
        Expression expected = AddExpression.of(
                MultiplyExpression.of(X, Z),
                MultiplyExpression.of(Y, Z)
        );
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(n(5), denominator).expand());
        assertEquals(expected.simplify(), expanded.getDenominator().simplify());
    }

    @Test
    void test70NestedNumericPowersInNumeratorAreExpanded() {
        Expression numerator = PowerExpression.of(PowerExpression.of(n(2), n(2)), n(3));
        assertFraction(n(64), Y, f(numerator, Y).expand());
    }

    @Test
    void test71NestedNumericPowersInDenominatorAreExpanded() {
        Expression denominator = PowerExpression.of(PowerExpression.of(n(2), n(2)), n(3));
        assertFraction(X, n(64), f(X, denominator).expand());
    }

    @Test
    void test72NestedFractionInNumeratorIsExpandedRecursively() {
        Expression numerator = f(PowerExpression.of(n(2), n(3)), n(5));
        Expression expectedNumerator = numerator.expand();
        assertFraction(expectedNumerator, Z, f(numerator, Z).expand());
    }

    @Test
    void test73NestedFractionInDenominatorIsExpandedRecursively() {
        Expression denominator = f(n(3), PowerExpression.of(n(2), n(3)));
        Expression expectedDenominator = denominator.expand();
        assertFraction(Z, expectedDenominator, f(Z, denominator).expand());
    }

    @Test
    void test74ZeroNumeratorRemainsZeroAfterExpansion() {
        assertFraction(n(0), Y, f(n(0), Y).expand());
    }

    @Test
    void test75SimpleSymbolicFractionIsExpansionIdempotent() {
        Expression fraction = f(X, Y);
        Expression once = fraction.expand();
        assertEquals(once, once.expand());
    }

    @Test
    void test76NestedPolynomialFractionIsExpansionIdempotent() {
        Expression numerator = MultiplyExpression.of(AddExpression.of(X, Y), Z);
        Expression denominator = PowerExpression.of(AddExpression.of(Y, Z), n(2));
        Expression once = f(numerator, denominator).expand();
        assertEquals(once.simplify(), once.expand().simplify());
    }

    @Test
    void test77NegativePowerInNumeratorRemainsAReciprocalExpression() {
        Expression negativePower = PowerExpression.of(X, n(-2));
        assertInstanceOf(FractionExpression.class, negativePower);
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(negativePower, Y).expand());
        assertEquals(negativePower.expand(), expanded.getNumerator());
    }

    @Test
    void test78AdditionContainingPowerInNumeratorIsExpandedRecursively() {
        Expression numerator = AddExpression.of(PowerExpression.of(X, n(2)), Y);
        Expression expandedNumerator = numerator.expand();
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(numerator, Z).expand());
        assertEquals(expandedNumerator, expanded.getNumerator());
    }

    @Test
    void test79AdditionContainingPowerInDenominatorIsExpandedRecursively() {
        Expression denominator = AddExpression.of(PowerExpression.of(Y, n(3)), Z);
        Expression expandedDenominator = denominator.expand();
        FractionExpression expanded = assertInstanceOf(FractionExpression.class, f(X, denominator).expand());
        assertEquals(expandedDenominator, expanded.getDenominator());
    }

    @Test
    void test80ExpansionDoesNotMutateTheOriginalFraction() {
        Expression numerator = MultiplyExpression.of(AddExpression.of(X, Y), Z);
        Expression denominator = PowerExpression.of(AddExpression.of(Y, Z), n(2));
        FractionExpression original = f(numerator, denominator);
        Expression originalNumerator = original.getNumerator();
        Expression originalDenominator = original.getDenominator();

        original.expand();

        assertEquals(originalNumerator, original.getNumerator());
        assertEquals(originalDenominator, original.getDenominator());
    }
}
