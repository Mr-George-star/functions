package net.george.maths.api.matrix;

import net.george.maths.api.Context;
import net.george.maths.api.ArithmeticExpression;
import net.george.maths.api.basic.Expression;
import net.george.maths.api.feature.UnsupportedInEquation;
import net.george.maths.api.utils.ComparisonResult;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public abstract class AbstractMatrixExpression<T extends AbstractMatrixExpression<T>> implements ArithmeticExpression, UnsupportedInEquation {
    protected final Expression[][] entries;

    protected AbstractMatrixExpression(@NotNull Expression[][] entries) {
        if (entries.length == 0) {
            throw new IllegalArgumentException("Matrix cannot be empty");
        }
        if (entries[0].length == 0) {
            throw new IllegalArgumentException("Matrix cannot have empty row!");
        }
        int rowLength = entries[0].length;
        for (Expression[] row : entries) {
            if (row.length != rowLength) {
                throw new IllegalArgumentException("The length of each row must be consistent!");
            }
        }
        this.entries = Arrays.stream(entries).map(Expression[]::clone).toArray(Expression[][]::new);
    }

    @NotNull
    public Expression get(int row, int column) {
        return this.entries[row][column];
    }

    public int rows() {
        return this.entries.length;
    }

    public int columns() {
        return this.entries[0].length;
    }

    public boolean isSquare() {
        return this.rows() == this.columns();
    }

    @Override
    @NotNull
    public abstract Expression evaluate(@NotNull Context context);

    @Override
    @NotNull
    public abstract Expression simplify();

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    @NotNull
    public ComparisonResult compareTo(@NotNull Context context, @NotNull ArithmeticExpression other) {
        throw ArithmeticExpression.incomparableExpression();
    }

    @NotNull
    public abstract T transpose();

    /**
     * Obtain the minor of a matrix or a determinant
     * @param row selected row
     * @param column selected column
     * @return The minor obtained based on the input row and column
     */
    @NotNull
    public abstract T getMinor(int row, int column);

    /**
     * Obtain the algebraic cofactor of a matrix or determinant, it's obtained by multiplying the minor by (-1)<sup>row + column</sup>.
     * @param row selected row
     * @param column selected column
     * @return The algebraic cofactor obtained based on the input row and column
     */
    @NotNull
    public abstract Expression getCofactor(int row, int column);
}
