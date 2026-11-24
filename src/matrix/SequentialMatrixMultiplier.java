package matrix;

public class SequentialMatrixMultiplier implements MatrixMultiplier {


    public static void validate(Matrix a, Matrix b) {
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        throw new UnsupportedOperationException("TODO");
    }

    static void computeRow(Matrix a, Matrix b, Matrix c, int i, int n, int p) {
    }

    @Override
    public String getName() {
        return "Sequential";
    }
}
