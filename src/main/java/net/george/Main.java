package net.george;

import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.IndependentVariable;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.basic.range.DiscreteRange;
import net.george.maths.api.calculation.*;
import net.george.maths.api.value.IntegerValue;
import net.george.maths.api.value.NaturalValue;
import net.george.maths.api.value.RationalValue;
import net.george.maths.api.value.symbol.SymbolValue;

public class Main {
    public static void main(String[] args) {
//        test(DeterminantExpression.of(new NegatableExpression[][]{
//                new NegatableExpression[]{MathValue.wrap(2), MathValue.wrap(4)},
//                new NegatableExpression[]{MathValue.wrap(8), MathValue.wrap(16)}
//        }));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 100, 1),
                value -> value
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 20, 1),
                value -> PowerExpression.of(value, NaturalValue.of(2))
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(10, 1, -1),
                value -> PowerExpression.of(value, NaturalValue.of(2))
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 19, 2),
                value -> value
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(20, 2, -3),
                value -> value
        ));
        testC(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 10, 1),
                value -> AddExpression.of(PowerExpression.of(value, NaturalValue.of(2)), MultiplyExpression.of(NaturalValue.of(2), SymbolValue.X, value), MathValue.ONE)
        ), Context.create().set(SymbolValue.X, NaturalValue.of(3)));
        testC(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 10, 1),
                value -> AddExpression.of(MultiplyExpression.of(SymbolValue.X, PowerExpression.of(value, NaturalValue.of(2))), MultiplyExpression.of(SymbolValue.Y, value), MultiplyExpression.of(SymbolValue.X, SymbolValue.Y))
        ), Context.create().set(SymbolValue.X, NaturalValue.of(2)).set(SymbolValue.Y, NaturalValue.of(5)));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 10, 1),
                value -> MultiplyExpression.of(MathValue.NEGATIVE_ONE, PowerExpression.of(value, NaturalValue.of(2)))
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                value -> MultiplyExpression.of(value, ReciprocalExpression.of(NaturalValue.of(2)))
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 5, 1),
                value -> PowerExpression.of(AddExpression.of(value, MathValue.ONE), NaturalValue.of(3))
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                ReciprocalExpression::of
        ));
        testC(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 6, 1),
                value -> MultiplyExpression.of(PowerExpression.of(SymbolValue.X, value), ReciprocalExpression.of(value))
        ), Context.create().set(SymbolValue.X, NaturalValue.of(2)));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 10, 3),
                value -> value
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 10, 4),
                value -> value
        ));
        spl();
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 3, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(IntegerValue.of(1), i, IntegerValue.of(1)),
                        j -> j
                )
        ));
        testC(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(SymbolValue.X, SymbolValue.Y, SymbolValue.S),
                i -> i
        ), Context.create().set(SymbolValue.X, IntegerValue.of(2)).set(SymbolValue.Y, IntegerValue.of(12)).set(SymbolValue.S, IntegerValue.of(2)));
        testC(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(SymbolValue.X, SymbolValue.Y, SymbolValue.S),
                i -> i
        ), Context.create().set(SymbolValue.X, IntegerValue.of(15)).set(SymbolValue.Y, IntegerValue.of(3)).set(SymbolValue.S, IntegerValue.of(-3)));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 5, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(IntegerValue.of(2), i, IntegerValue.of(1)),
                        j -> j
                )
        ));
        // meaningless
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(2, 5, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(i, AddExpression.of(i, IntegerValue.of(2)), IntegerValue.of(1)),
                        j -> j
                )
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(IntegerValue.of(1), IntegerValue.of(10), i),
                        j -> j
                )
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 3, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(IntegerValue.of(1), i, IntegerValue.of(1)),
                        j -> SummationExpression.of(
                                IndependentVariable.K, DiscreteRange.of(IntegerValue.of(1), j, IntegerValue.of(1)),
                                k -> k
                        )
                )
        ));
        testC(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> AddExpression.of(MultiplyExpression.of(SymbolValue.X, i), PowerExpression.of(i, IntegerValue.of(2)))
        ), Context.create().set(SymbolValue.X, IntegerValue.of(2)));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(2, 5, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(i, IntegerValue.of(10), i),
                        j -> j
                )
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(i, AddExpression.of(i, IntegerValue.of(3)), i),
                        j -> SummationExpression.of(
                                IndependentVariable.K, DiscreteRange.of(IntegerValue.of(1), j, IntegerValue.of(1)),
                                k -> k
                        )
                )
        ));
        spl();
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 5, 1),
                i -> i
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 5, 1),
                Expression::negate
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> MultiplyExpression.of(i.negate(), ReciprocalExpression.of(MathValue.wrap(2)))
        ));
        testC(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(MathValue.wrap(1), SymbolValue.N, MathValue.wrap(1)),
                i -> AddExpression.of(i, MathValue.wrap(1))
        ), Context.create().set(SymbolValue.N, MathValue.wrap(5)));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 9, 2),
                i -> i
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(9, 1, -2),
                i -> i
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(5, 1, 1),
                i -> i
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(3, 3, 1),
                i -> i
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 3, 1),
                i -> ProductExpression.of(
                        IndependentVariable.J, DiscreteRange.of(MathValue.wrap(1), i, MathValue.wrap(1)),
                        j -> j
                )
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(MathValue.wrap(1), i, MathValue.wrap(1)),
                        j -> j
                )
        ));
        test(SummationExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> ProductExpression.of(
                        IndependentVariable.J, DiscreteRange.of(MathValue.wrap(1), i, MathValue.wrap(1)),
                        j -> j
                )
        ));
        test(ProductExpression.of(
                IndependentVariable.I, DiscreteRange.of(1, 4, 1),
                i -> SummationExpression.of(
                        IndependentVariable.J, DiscreteRange.of(MathValue.wrap(1), i, MathValue.wrap(1)),
                        j -> ProductExpression.of(
                                IndependentVariable.K, DiscreteRange.of(MathValue.wrap(1), j, MathValue.wrap(1)),
                                k -> k
                        )
                )
        ));
        spl();
        test(CombinationExpression.of(
                IntegerValue.of(0), IntegerValue.of(0)
        ));
        test(CombinationExpression.of(
                IntegerValue.of(5), IntegerValue.of(0)
        ));
        test(CombinationExpression.of(
                IntegerValue.of(5), IntegerValue.of(5)
        ));
        test(CombinationExpression.of(
                IntegerValue.of(5), IntegerValue.of(2)
        ));
        test(CombinationExpression.of(
                IntegerValue.of(10), IntegerValue.of(3)
        ));
        test(CombinationExpression.of(
                IntegerValue.of(100), IntegerValue.of(50)
        ));
        spl();
        test(PowerExpression.of(
                IntegerValue.of(34225), RationalValue.of(1, 2)
        ));
    }

    private static void spl() {
        System.out.println("_____");
    }

    private static void test(Expression expr) {
        System.out.println(expr.toString());
        System.out.println(expr.evaluate(Context.create()));
        System.out.println(expr.simplify());
    }

    private static void testC(Expression expr, Context context) {
        System.out.println(expr.toString());
        System.out.println(expr.evaluate(context));
        System.out.println(expr.simplify());
    }
}