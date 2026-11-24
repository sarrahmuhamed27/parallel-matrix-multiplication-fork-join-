package matrix;

/**
 * Holds the 2D data of a matrix and provides basic operations.
 * OWNER: Person 1
 *
 * TODO (Person 1):
 *  - Add private fields: double[][] data, int rows, int cols.
 *  - Constructors must reject non-positive sizes / null / ragged arrays (IllegalArgumentException).
 *  - The double[][] constructor should COPY the values.
 */
public class Matrix {

    /** Creates a rows x cols matrix filled with zeros. */
    public Matrix(int rows, int cols) {
        // TODO
    }

    /** Creates a matrix by copying the given 2D array. */
    public Matrix(double[][] values) {
        // TODO
    }

    public int getRowCount() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public int getColCount() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public double get(int row, int col) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void set(int row, int col, double value) {
        // TODO
    }

    /** Direct access to one row (the multipliers use it for speed). */
    public double[] getRow(int row) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** True if same size and every cell differs by at most eps. Used to compare parallel vs sequential. */
    public boolean approxEquals(Matrix other, double eps) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String toString() {
        // TODO (optional): readable printing for small matrices
        return super.toString();
    }
}
