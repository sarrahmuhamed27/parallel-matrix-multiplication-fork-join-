package matrix;

public class SequentialMatrixMultiplier implements MatrixMultiplier {

    public static void validate(Matrix a, Matrix b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Input matrices cannot be null.");
        }
        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException(
                "Incompatible matrix dimensions: A is "
                + a.getRowCount() + "x" + a.getColCount()
                + " and B is "
                + b.getRowCount() + "x" + b.getColCount() + "."
            );
        }
    }

    static void computeRow(Matrix a, Matrix b, Matrix c, int i, int n, int p) {
        double[] aRow = a.getRow(i);
        double[] cRow = c.getRow(i);

        for (int k = 0; k < n; k++) {
            double aik = aRow[k];
            double[] bRow = b.getRow(k);
            for (int j = 0; j < p; j++) {
                cRow[j] += aik * bRow[j];
            }
        }
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        validate(a, b);

        int m = a.getRowCount();
        int n = a.getColCount();
        int p = b.getColCount();

        Matrix result = new Matrix(m, p);

        for (int i = 0; i < m; i++) {
            computeRow(a, b, result, i, n, p);
        }

        return result;
    }

    @Override
    public String getName() {
        return "Sequential";
    }
}