package matrix;

/**
 * Baseline single-threaded multiplication.
 * OWNER: Person 2
 */
public class SequentialMatrixMultiplier implements MatrixMultiplier {

    /**
     * Shared validation used by ALL multipliers (so errors behave the same everywhere).
     * TODO (Person 2): throw IllegalArgumentException if a or b is null, or
     * a.getColCount() != b.getRowCount(). Use a clear message that includes both sizes.
     */
    public static void validate(Matrix a, Matrix b) {
        // TODO
    }

    /**
     * TODO (Person 2): validate, create C (m x p), fill it with the classic triple loop.
     * Tip: loop order i-k-j is faster than i-j-k because it reads memory in order.
     */
    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Computes ONE row (row i) of C. Package-private so the Fork/Join classes can reuse it.
     * TODO (Person 2): c[i][j] += a[i][k] * b[k][j] for all k, j.
     */
    static void computeRow(Matrix a, Matrix b, Matrix c, int i, int n, int p) {
        // TODO
    }

    @Override
    public String getName() {
        return "Sequential";
    }
}
