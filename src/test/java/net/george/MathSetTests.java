package net.george;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.basic.set.*;
import net.george.maths.api.utils.ComparisonResult;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MathSetTests {
    private static MathValue<?> n(long value) {
        return MathValue.wrap(value);
    }

    private static Interval i(ArithmeticExpression lower, ArithmeticExpression upper, BoundType lowerType, BoundType upperType) {
        return Interval.of(lower, upper, lowerType, upperType);
    }

    private static Interval i(long lower, long upper, BoundType lowerType, BoundType upperType) {
        return i(n(lower), n(upper), lowerType, upperType);
    }

    private static UnionSet u(MathSet... sets) {
        return UnionSet.of(Arrays.asList(sets));
    }

    private static void check(MathSet expected, MathSet actual) {
        assertEquals(expected, actual);
    }

    @Test
    void testUnion() {
        Context context = Context.create();

        // 1. Overlapping intervals
        check(
                i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 2. Disjoint intervals
        check(
                u(
                        i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                        i(5, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(5, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 3. Intervals sharing an included endpoint
        check(
                i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 4. Both intervals exclude their shared endpoint
        check(
                u(
                        i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                        i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context,
                                i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );

        // 5. The second interval includes the shared endpoint
        check(
                i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 6. The first interval includes the shared endpoint
        check(
                i(1, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );

        // 7. One interval contains the other
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(2, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 8. Two separated intervals
        check(
                u(
                        i(1, 2, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                        i(3, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 2, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(3, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 9. Three overlapping intervals
        check(
                i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context,
                                i(3, 6, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                                i(5, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        )
        );

        // 10. Empty set union interval
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                MathSet.empty().union(context,
                        i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 11. Empty set union empty set
        check(MathSet.empty(), MathSet.empty().union(context, MathSet.empty()));

        // 12. Explicit sets
        check(
                ExplicitSet.of(n(1), n(2), n(3), n(4), n(5), n(6)),
                ExplicitSet.of(n(1), n(3), n(5))
                        .union(context,
                                ExplicitSet.of(n(2), n(4), n(6)))
        );

        // 13. Explicit set partially covered by interval
        check(
                u(
                        i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                        ExplicitSet.of(n(1))
                ),
                ExplicitSet.of(n(1), n(2), n(3))
                        .union(context,
                                i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 14. Explicit set partially overlapping interval
        check(
                u(
                        ExplicitSet.of(n(1), n(5)),
                        i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                ),
                ExplicitSet.of(n(1), n(3), n(5))
                        .union(context,
                                i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 15. Universal set
        check(
                MathSet.universal(),
                MathSet.universal().union(context,
                        i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
    }

    @Test
    void testUnionBoundaries() {
        Context context = Context.create();

        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context, i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context, i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                u(
                        i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                        i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context, i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                        .union(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                u(
                        i(1, 3, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                        i(3, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                ),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE))
        );
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .union(context, i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context, i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                        .union(context, i(1, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE))
        );
    }

    @Test
    void testUnionProperties() {
        Context context = Context.create();

        // Group 1: Commutativity
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(1), n(3), n(7));

            check(a.union(context, b), b.union(context, a));
            check(a.union(context, c), c.union(context, a));
        }

        // Group 2: Associativity
        {
            MathSet a = i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(2, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = i(4, 7, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);

            check(
                    a.union(context, b).union(context, c),
                    a.union(context, b.union(context, c))
            );
            check(
                    a.union(context, c).union(context, b),
                    a.union(context, c.union(context, b))
            );
        }

        // Group 3: Idempotence
        {
            MathSet a = i(1, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(1), n(3), n(5));

            check(a, a.union(context, a));
            check(b, b.union(context, b));
        }

        // Group 4: Identity
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(2), n(4));

            check(a, a.union(context, MathSet.empty()));
            check(b, MathSet.empty().union(context, b));
        }

        // Group 5: Universal set
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(2), n(4));

            check(MathSet.universal(), a.union(context, MathSet.universal()));
            check(MathSet.universal(), MathSet.universal().union(context, b));
        }

        // Group 6: Absorption
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(2), n(4));

            check(a, a.union(context, a.intersect(context, b)));
            check(b, b.union(context, b.intersect(context, c)));
        }

        // Group 7: Distributivity
        {
            MathSet a = i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(2, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);
            MathSet c = i(4, 7, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);

            check(
                    a.union(context, b.intersect(context, c)),
                    a.union(context, b).intersect(context, a.union(context, c))
            );
            check(
                    a.union(context, b.intersect(context, c)),
                    a.union(context, b).intersect(context, a.union(context, c))
            );
        }

        // Group 8: Absorption with different set types
        {
            MathSet a = ExplicitSet.of(n(1), n(2), n(3));
            MathSet b = i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(4), n(6));

            check(a, a.union(context, a.intersect(context, b)));
            check(b, b.union(context, b.intersect(context, c)));
        }

        // Group 9: Empty set
        {
            MathSet a = MathSet.empty();
            MathSet b = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(1), n(2));

            check(b, a.union(context, b));
            check(c, c.union(context, a));
        }

        // Group 10: Repeated operands
        {
            MathSet a = i(1, 4, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);
            MathSet b = i(3, 6, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = i(5, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);

            check(a.union(context, b), a.union(context, b).union(context, a));
            check(b.union(context, c), b.union(context, c).union(context, b));
        }
    }

    @Test
    void testIntersect() {
        Context context = Context.create();

        // 1. Overlapping intervals
        check(
                i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 2. Disjoint intervals
        check(
                MathSet.empty(),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(5, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 3. Shared included endpoint
        check(
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 4. First interval excludes shared endpoint
        check(
                MathSet.empty(),
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .intersect(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 5. Second interval excludes shared endpoint
        check(
                MathSet.empty(),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );

        // 6. First interval includes shared endpoint
        check(
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(3, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 7. One interval contained in another
        check(
                i(2, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(2, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 8. Three intervals
        check(
                i(3, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context,
                                i(3, 6, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                                i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 9. Empty set intersect interval
        check(
                MathSet.empty(),
                MathSet.empty().intersect(context,
                        i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 10. Empty set intersect empty set
        check(
                MathSet.empty(),
                MathSet.empty().intersect(context, MathSet.empty())
        );

        // 11. Explicit sets
        check(
                ExplicitSet.of(n(2), n(3)),
                ExplicitSet.of(n(1), n(2), n(3), n(4))
                        .intersect(context,
                                ExplicitSet.of(n(2), n(3), n(5)))
        );

        // 12. Explicit set intersect interval
        check(
                ExplicitSet.of(n(2), n(3), n(4)),
                ExplicitSet.of(n(1), n(2), n(3), n(4))
                        .intersect(context,
                                i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 13. Explicit set partially inside interval
        check(
                ExplicitSet.of(n(3)),
                ExplicitSet.of(n(1), n(3), n(5))
                        .intersect(context,
                                i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 14. Explicit set outside interval
        check(
                MathSet.empty(),
                ExplicitSet.of(n(1), n(2), n(3))
                        .intersect(context,
                                i(4, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 15. Universal set
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                MathSet.universal().intersect(context,
                        i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
    }

    @Test
    void testIntersectBoundaries() {
        Context context = Context.create();

        check(
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                MathSet.empty(),
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .intersect(context, i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                MathSet.empty(),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                MathSet.empty(),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 3, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(1, 3, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE))
        );
        check(
                i(1, 3, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 3, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );
        check(
                i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(2, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                        .intersect(context, i(2, 6, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                MathSet.empty(),
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .intersect(context, i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );
    }

    @Test
    void testIntersectProperties() {
        Context context = Context.create();

        // Group 1: Commutativity
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(1), n(3), n(7));

            check(a.intersect(context, b), b.intersect(context, a));
            check(a.intersect(context, c), c.intersect(context, a));
        }

        // Group 2: Associativity
        {
            MathSet a = i(1, 7, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(2, 6, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = i(3, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);

            check(
                    a.intersect(context, b).intersect(context, c),
                    a.intersect(context, b.intersect(context, c))
            );
            check(
                    a.intersect(context, c).intersect(context, b),
                    a.intersect(context, c.intersect(context, b))
            );
        }

        // Group 3: Idempotence
        {
            MathSet a = i(1, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(1), n(3), n(5));

            check(a, a.intersect(context, a));
            check(b, b.intersect(context, b));
        }

        // Group 4: Identity
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(2), n(4));

            check(a, a.intersect(context, MathSet.universal()));
            check(b, MathSet.universal().intersect(context, b));
        }

        // Group 5: Empty set
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(2), n(4));

            check(MathSet.empty(), a.intersect(context, MathSet.empty()));
            check(MathSet.empty(), MathSet.empty().intersect(context, b));
        }

        // Group 6: Absorption
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(2), n(4));

            check(a, a.intersect(context, a.union(context, b)));
            check(b, b.intersect(context, b.union(context, c)));
        }

        // Group 7: Distributivity
        {
            MathSet a = i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(2, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);
            MathSet c = i(4, 7, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);

            check(
                    a.intersect(context, b.union(context, c)),
                    a.intersect(context, b).union(context, a.intersect(context, c))
            );
            check(
                    b.intersect(context, a.union(context, c)),
                    b.intersect(context, a).union(context, b.intersect(context, c))
            );
        }

        // Group 8: ExplicitSet
        {
            MathSet a = ExplicitSet.of(n(1), n(2), n(3), n(4));
            MathSet b = ExplicitSet.of(n(2), n(3), n(5));
            MathSet c = i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE);

            check(
                    a.intersect(context, b),
                    b.intersect(context, a)
            );
            check(
                    a.intersect(context, c),
                    c.intersect(context, a)
            );
        }

        // Group 9: Repeated operands
        {
            MathSet a = i(1, 4, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);
            MathSet b = i(3, 6, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = i(5, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);

            check(a.intersect(context, b), a.intersect(context, b).intersect(context, a));
            check(b.intersect(context, c), b.intersect(context, c).intersect(context, b));
        }

        // Group 10: Intersection with a subset
        {
            MathSet a = i(1, 10, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 7, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);
            MathSet c = ExplicitSet.of(n(4), n(6));

            check(b, a.intersect(context, b));
            check(c, a.intersect(context, c));
        }
    }

    @Test
    void testSubtract() {
        Context context = Context.create();

        // 1. Remove an interval from the middle
        check(
                u(
                        i(4, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                        i(1, 2, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 2. Remove the entire interval
        check(
                MathSet.empty(),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 3. Remove everything except the right part
        check(
                i(4, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(1, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 4. Remove everything except the left part
        check(
                i(1, 2, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(2, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 5. The right endpoint remains
        check(
                u(
                        i(5, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                        i(1, 2, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(2, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );

        // 6. Both removed endpoints are exclusive
        check(
                u(
                        i(4, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                        i(1, 2, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(2, 4, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE))
        );

        // 7. Lower endpoint included, upper endpoint excluded
        check(
                u(
                        i(4, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                        i(1, 2, BoundType.INCLUSIVE, BoundType.EXCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(2, 4, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );

        // 8. Lower endpoint excluded, upper endpoint included
        check(
                u(
                        i(4, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                        i(1, 2, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(2, 4, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );

        // 9. Shared included endpoint
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(5, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 10. Second interval excludes shared endpoint
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(5, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );

        // 11. Disjoint intervals
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(6, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 12. Minuend contained in subtrahend
        check(
                MathSet.empty(),
                i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 13. Remove a single point
        check(
                u(
                        i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                        i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 14. Subtract an empty interval
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(3, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );

        // 15. Empty minuend
        check(
                MathSet.empty(),
                i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 16. Subtract a negative infinite interval
        check(
                i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(InfinityExpression.negative(), n(3), BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );

        // 17. Subtract a positive infinite interval
        check(
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(n(3), InfinityExpression.positive(), BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );

        // 18. Two partially overlapping infinite intervals
        check(
                i(InfinityExpression.negative(), n(2),
                        BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                i(InfinityExpression.negative(), n(5),
                        BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context,
                                i(n(2), InfinityExpression.positive(), BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );

        // 19. Universal interval minus a finite interval
        check(
                u(
                        i(InfinityExpression.negative(), n(2), BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                        i(n(4), InfinityExpression.positive(), BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                ),
                i(InfinityExpression.negative(), InfinityExpression.positive(),
                        BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                        .subtract(context,
                                i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );

        // 20. Universal interval minus a single point
        check(
                u(
                        i(InfinityExpression.negative(), n(0), BoundType.EXCLUSIVE, BoundType.EXCLUSIVE),
                        i(n(0), InfinityExpression.positive(), BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                ),
                i(InfinityExpression.negative(), InfinityExpression.positive(),
                        BoundType.EXCLUSIVE, BoundType.EXCLUSIVE)
                        .subtract(context,
                                i(0, 0, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
    }

    @Test
    void testSubtractBoundaries() {
        Context context = Context.create();

        check(
                MathSet.empty(),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                ExplicitSet.of(n(1), n(5)),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(1, 5, BoundType.EXCLUSIVE, BoundType.EXCLUSIVE))
        );
        check(
                ExplicitSet.of(n(5)),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(1, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );
        check(
                ExplicitSet.of(n(1)),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(1, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE))
        );
        check(
                i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                u(
                        i(1, 3, BoundType.INCLUSIVE, BoundType.EXCLUSIVE),
                        i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE)
                ),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(3, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE))
        );
        check(
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE),
                i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE)
                        .subtract(context, i(5, 6, BoundType.EXCLUSIVE, BoundType.INCLUSIVE))
        );
    }

    @Test
    void testSubtractProperties() {
        Context context = Context.create();

        // Group 1: Identity
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(2), n(4));
            MathSet c = i(3, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);

            check(a, a.subtract(context, MathSet.empty()));
            check(b, b.subtract(context, MathSet.empty()));
        }

        // Group 2: Empty minuend
        {
            MathSet a = MathSet.empty();
            MathSet b = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(2), n(4));

            check(MathSet.empty(), a.subtract(context, b));
            check(MathSet.empty(), a.subtract(context, c));
        }

        // Group 3: Self subtraction
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(1), n(2), n(3));

            check(MathSet.empty(), a.subtract(context, a));
            check(MathSet.empty(), b.subtract(context, b));
        }

        // Group 4: Universal set
        {
            MathSet a = i(1, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = ExplicitSet.of(n(1), n(2), n(3));

            check(MathSet.empty(), a.subtract(context, MathSet.universal()));
            check(MathSet.empty(), b.subtract(context, MathSet.universal()));
        }

        // Group 5: Subtracting disjoint sets
        {
            MathSet a = i(1, 3, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(5, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(10), n(11));

            check(a, a.subtract(context, b));
            check(a, a.subtract(context, c));
        }

        // Group 6: Subtracting a subset
        {
            MathSet a = i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 5, BoundType.INCLUSIVE, BoundType.INCLUSIVE);

            check(
                    MathSet.empty(),
                    a.subtract(context, a.union(context, b))
            );
            check(
                    MathSet.empty(),
                    b.subtract(context, a)
            );
        }

        // Group 7: Difference and intersection are disjoint
        {
            MathSet a = i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(2), n(4));

            check(
                    MathSet.empty(),
                    a.subtract(context, b).intersect(context, b)
            );
            check(
                    MathSet.empty(),
                    a.subtract(context, c).intersect(context, c)
            );
        }

        // Group 8: Difference decomposition
        {
            MathSet a = i(1, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(3, 5, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = ExplicitSet.of(n(2), n(4), n(6));

            check(
                    a,
                    a.subtract(context, b).union(context, a.intersect(context, b))
            );
            check(
                    a,
                    a.subtract(context, c).union(context, a.intersect(context, c))
            );
        }

        // Group 9: Subtracting a union
        {
            MathSet a = i(1, 10, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(2, 4, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet c = i(6, 8, BoundType.INCLUSIVE, BoundType.INCLUSIVE);

            check(
                    a.subtract(context, b.union(context, c)),
                    a.subtract(context, b).intersect(context, a.subtract(context, c))
            );
            check(
                    a.subtract(context, b.union(context, c)),
                    a.subtract(context, c).intersect(context, a.subtract(context, b))
            );
        }

        // Group 10: Subtracting successively
        {
            MathSet a = i(1, 10, BoundType.INCLUSIVE, BoundType.INCLUSIVE);
            MathSet b = i(2, 5, BoundType.INCLUSIVE, BoundType.EXCLUSIVE);
            MathSet c = i(4, 8, BoundType.EXCLUSIVE, BoundType.INCLUSIVE);

            check(
                    a.subtract(context, b).subtract(context, c),
                    a.subtract(context, b.union(context, c))
            );
            check(
                    a.subtract(context, c).subtract(context, b),
                    a.subtract(context, b.union(context, c))
            );
        }
    }

    @Test
    void testComparison() {
        Context context = Context.create();

        assertEquals(ComparisonResult.LESS, n(1).compareTo(context, n(2)));
        assertEquals(ComparisonResult.EQUAL, n(2).compareTo(context, n(2)));
        assertEquals(ComparisonResult.GREATER, n(3).compareTo(context, n(2)));
    }
}
