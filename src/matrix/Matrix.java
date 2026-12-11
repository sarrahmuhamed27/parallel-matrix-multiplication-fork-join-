package matrix;

import java.util.Arrays;
import java.util.Locale;

public class Matrix {

    private final double[][] data;
    private final int rows;
    private final int cols;

    public Matrix(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException(
                "Rows and columns must be positive, got: " + rows + "x" + cols
            );
        }

        this.rows = rows;
        this.cols = cols;
        this.data = new double[rows][cols];
    }

    public Matrix(double[][] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Matrix cannot be null or empty.");
        }

        if (values[0] == null || values[0].length == 0) {
            throw new IllegalArgumentException("Matrix rows cannot be null or empty.");
        }

        this.rows = values.length;
        this.cols = values[0].length;
        this.data = new double[rows][];

        for (int i = 0; i < rows; i++) {
            if (values[i] == null || values[i].length != cols) {
                throw new IllegalArgumentException(
                    "All rows must be non-null and have length " + cols + " (failed at row " + i + ")."
                );
            }
            this.data[i] = Arrays.copyOf(values[i], cols);
        }
    }

    /** Creates an n x n identity matrix (used in tests). */
    public static Matrix identity(int n) {
        Matrix m = new Matrix(n, n);
        for (int i = 0; i < n; i++) {
            m.data[i][i] = 1.0;
        }
        return m;
    }

    public int getRowCount() {
        return rows;
    }

    public int getColCount() {
        return cols;
    }

    public double get(int row, int col) {
        return data[row][col];
    }

    public void set(int row, int col, double value) {
        data[row][col] = value;
    }

    /**
     * Returns a COPY of the row, so outside code cannot change the matrix by accident
     * (this keeps the encapsulation of the Matrix class).
     */
    public double[] getRow(int row) {
        return Arrays.copyOf(data[row], cols);
    }

    /**
     * Returns the real internal row array without copying.
     * Package-private on purpose: only the multipliers / generator in this package use it,
     * because copying every row inside the hot loops would make the benchmark slow.
     */
    double[] rawRow(int row) {
        return data[row];
    }

    /**
     * Compares two matrices using an absolute + relative tolerance:
     * |x - y| <= eps * max(1, |x|, |y|). A purely absolute eps is too strict for big values
     * (a 1024x1024 product has entries around 25,000).
     */
    public boolean approxEquals(Matrix other, double eps) {
        if (eps < 0 || Double.isNaN(eps)) {
            throw new IllegalArgumentException("Tolerance eps must be non-negative: " + eps);
        }

        if (other == null) {
            return false;
        }

        if (this.rows != other.rows || this.cols != other.cols) {
            return false;
        }

        for (int i = 0; i < rows; i++) {
            double[] rowA = this.data[i];
            double[] rowB = other.data[i];
            for (int j = 0; j < cols; j++) {
                double x = rowA[j];
                double y = rowB[j];
                double scale = Math.max(1.0, Math.max(Math.abs(x), Math.abs(y)));
                if (!(Math.abs(x - y) <= eps * scale)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public String toString() {
        final int maxPrint = 10;
        int rowLimit = Math.min(rows, maxPrint);
        int colLimit = Math.min(cols, maxPrint);

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < rowLimit; i++) {
            result.append("[ ");
            for (int j = 0; j < colLimit; j++) {
                result.append(String.format(Locale.US, "%8.2f ", data[i][j]));
            }
            if (cols > maxPrint) {
                result.append("... ");
            }
            result.append("]\n");
        }

        if (rows > maxPrint) {
            result.append("... (").append(rows).append("x").append(cols).append(" matrix)\n");
        }

        return result.toString();
    }
}