package matrix;

public class Matrix {

    /** Creates a rows x cols matrix filled with zeros. */
    public Matrix(int rows, int cols) {
    }

    /** Creates a matrix by copying the given 2D array. */
    public Matrix(double[][] values) {
    }

    public int getRowCount() {
        throw new UnsupportedOperationException("TODO");
    }

    public int getColCount() {
        throw new UnsupportedOperationException("TODO");
    }

    public double get(int row, int col) {
        throw new UnsupportedOperationException("TODO");
    }

    public void set(int row, int col, double value) {
    }

    public double[] getRow(int row) {
        throw new UnsupportedOperationException("TODO");
    }
    public boolean approxEquals(Matrix other, double eps) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
