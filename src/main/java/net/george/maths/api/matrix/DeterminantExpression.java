package net.george.maths.api.matrix;

import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.Context;
import net.george.maths.api.MathValue;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.basic.InfinityExpression;
import net.george.maths.api.basic.ReciprocalExpression;
import net.george.maths.api.calculation.AddExpression;
import net.george.maths.api.calculation.MultiplyExpression;
import net.george.maths.api.sign.Sign;
import net.george.maths.api.utils.ComparisonResult;
import net.george.maths.api.utils.ExpressionComparisonUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;

public class DeterminantExpression extends AbstractMatrixExpression<DeterminantExpression> implements Expression {
    private DeterminantExpression(@NotNull Expression[][] entries) {
        super(entries);
        if (!this.isSquare()) {
            throw new IllegalArgumentException("Determinants should always be square!");
        }
    }

    @NotNull
    public static DeterminantExpression of(@NotNull Expression[][] entries) {
        return new DeterminantExpression(entries);
    }

    @Override
    @NotNull
    public Expression evaluate(@NotNull Context context) {
        Expression[][] evaluated = new Expression[this.rows()][this.columns()];
        for (int i = 0; i < this.rows(); i++) {
            for (int j = 0; j < this.columns(); j++) {
                evaluated[i][j] = this.entries[i][j].evaluate(context);
            }
        }
        DeterminantExpression evaluatedDet = of(evaluated);
        if (this.rows() == 1) {
            return evaluatedDet.get(0, 0);
        }
        if (this.rows() == 2) {
            return AddExpression.of(
                            MultiplyExpression.of(evaluatedDet.get(0, 0), evaluatedDet.get(1, 1)),
                            MultiplyExpression.of(evaluatedDet.get(0, 1), evaluatedDet.get(1, 0)))
                    .evaluate(context);
        }
        Expression result = MathValue.ZERO;
        for (int j = 0; j < evaluatedDet.columns(); j++) {
            result = AddExpression.of(result, MultiplyExpression.of(evaluated[0][j], evaluatedDet.getCofactor(0, j)));
        }
        return result.evaluate(context);
    }

    @Override
    @NotNull
    public Expression simplify() {
        final int n = this.rows();
        final int m = this.columns();

        Expression[][] result = new Expression[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                result[i][j] = this.entries[i][j].simplify();
            }
        }

        if (n == 1) {
            return result[0][0];
        }
        if (n == 2) {
            return AddExpression.subtract(
                            MultiplyExpression.of(result[0][0], result[1][1]),
                            MultiplyExpression.of(result[0][1], result[1][0]))
                    .simplify();
        }

        for (int i = 0; i < n; i++) {
            boolean allZero = true;
            for (Expression expression : result[i]) {
                if (!expression.isZero()) {
                    allZero = false;
                    break;
                }
            }
            if (allZero) {
                return MathValue.ZERO;
            }

            for (int i1 = i + 1; i1 < n; i1++) {
                if (ExpressionComparisonUtils.areProportional(List.of(result[i]), List.of(result[i1]))) {
                    return MathValue.ZERO;
                }
            }
        }

        Expression[][] columns = new Expression[m][n];
        for (int j = 0; j < m; j++) {
            for (int i = 0; i < n; i++) {
                columns[j][i] = result[i][j];
            }
        }

        for (int j = 0; j < m; j++) {
            boolean allZero = true;

            for (Expression expression : columns[j]) {
                if (!expression.isZero()) {
                    allZero = false;
                    break;
                }
            }
            if (allZero) {
                return MathValue.ZERO;
            }

            for (int j1 = j + 1; j1 < m; j1++) {
                if (ExpressionComparisonUtils.areProportional(List.of(columns[j]), List.of(columns[j1]))) {
                    return MathValue.ZERO;
                }
            }
        }
        return of(result);
    }

    @Override
    @NotNull
    public Expression reciprocal() {
        return ReciprocalExpression.of(this);
    }

    @Override
    public @NotNull Sign getSign() {
        return Sign.UNKNOWN;
    }

    @Override
    @NotNull
    public Expression negate() {
        return MultiplyExpression.of(MathValue.NEGATIVE_ONE, this);
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public ComparisonResult compareTo(Context context, ArithmeticExpression other) {
        if (other instanceof InfinityExpression infinity) {
            return infinity.isPositive() ? ComparisonResult.LESS : ComparisonResult.GREATER;
        }
        ArithmeticExpression evaluated = other.evaluate(context);
        if (evaluated == other) {
            return ComparisonResult.UNKNOWN;
        }
        return this.evaluate(context).compareTo(context, evaluated);
    }

    @Override
    @NotNull
    public DeterminantExpression transpose() {
        final int rows = this.rows();
        final int columns = this.columns();
        Expression[][] transposed = new Expression[columns][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                transposed[j][i] = this.entries[i][j];
            }
        }
        return of(transposed);
    }

    @Override
    @NotNull
    public DeterminantExpression getMinor(int row, int column) {
        if (row < 0 || row >= this.entries.length) {
            throw new IllegalArgumentException("Invalid row");
        }
        if (column < 0 || column >= this.entries[0].length) {
            throw new IllegalArgumentException("Invalid column");
        }
        int cRows = this.rows();
        int cColumns = this.columns();
        Expression[][] minor = new Expression[cRows - 1][cColumns - 1];
        int mR = 0;
        int mC = 0;
        for (int i = 0; i < cRows; i++) {
            if (i == row) {
                continue;
            }
            for (int j = 0; j < cColumns; j++) {
                if (j == column) {
                    continue;
                }
                minor[mR][mC] = this.entries[i][j];
                mC++;
            }
            mC = 0;
            mR++;
        }
        return of(minor);
    }

    @Override
    @NotNull
    public Expression getCofactor(int row, int column) {
        DeterminantExpression minor = this.getMinor(row, column);
        Expression sign = ((row + column) % 2 == 0) ? MathValue.ONE : MathValue.NEGATIVE_ONE;
        return MultiplyExpression.of(sign, minor);
    }

    @Override
    public boolean equals(Object another) {
        if (this == another) {
            return true;
        }
        if (another == null || getClass() != another.getClass()) {
            return false;
        }
        DeterminantExpression that = (DeterminantExpression) another;
        return Arrays.deepEquals(this.entries, that.entries);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(this.entries);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("Det[");
        for (int i = 0; i < this.rows(); i++) {
            for (int j = 0; j < this.columns(); j++) {
                builder.append("a").append(i).append(j);
                builder.append("=");
                builder.append(this.entries[i][j]);
                if (!(i == this.rows() - 1 && j == this.columns() - 1)) {
                    builder.append(", ");
                }
            }
        }
        return builder.append("]").toString();
    }
}
