package net.george.maths.api.utils;

import net.george.maths.api.basic.MonomialExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.calculation.PowerExpression;
import net.george.maths.api.value.IntegerValue;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;

@NonExtendable
public class ExpressionComparator implements Comparator<Expression> {
    public static final ExpressionComparator INSTANCE = new ExpressionComparator();

    private ExpressionComparator() {
    }

    @Override
    public int compare(@NotNull Expression left, @NotNull Expression right) {
        if (left instanceof MonomialExpression monomialLeft && right instanceof MonomialExpression monomialRight) {
            return Integer.compare(monomialRight.totalDegree(), monomialLeft.totalDegree());
        }
        if (left instanceof PowerExpression powerLeft && right instanceof PowerExpression powerRight) {
            if (powerLeft.getExponent() instanceof IntegerValue leftExponent && powerRight.getExponent() instanceof IntegerValue rightExponent) {
                return rightExponent.getValue().compareTo(leftExponent.getValue());
            }
        }
        return left.toString().compareTo(right.toString());
    }
}
