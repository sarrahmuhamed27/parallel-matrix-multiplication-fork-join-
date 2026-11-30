package matrix;

public class SequentialMatrixMultiplier implements MatrixMultiplier {

    @Override
    public String getName() {
        return "Sequential";
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {

        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException(
                    "Matrices cannot be multiplied"
            );
        }

        Matrix result = new Matrix(a.getRowCount(), b.getColCount());

        for (int i = 0; i < a.getRowCount(); i++) {

            for (int j = 0; j < b.getColCount(); j++) {

                double sum = 0;

                for (int k = 0; k < a.getColCount(); k++) {
                    sum += a.get(i, k) * b.get(k, j);
                }

                result.set(i, j, sum);
            }
        }

        return result;
    }
}