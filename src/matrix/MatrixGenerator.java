package matrix;

import java.util.Random;

public class MatrixGenerator {

    private static final double MAX_VALUE = 10.0;
    private final Random random;

    public MatrixGenerator(long seed) {
        this.random = new Random(seed);
    }

    public Matrix random(int rows, int cols) {
        Matrix matrix = new Matrix(rows, cols);

        for (int i = 0; i < rows; i++) {
            double[] row = matrix.rawRow(i);
            for (int j = 0; j < cols; j++) {
                row[j] = random.nextDouble() * MAX_VALUE;
            }
        }

        return matrix;
    }
}