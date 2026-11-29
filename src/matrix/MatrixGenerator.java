package matrix;
import java.util.Random;

public class MatrixGenerator {

    private Random random;

    public MatrixGenerator(long seed) {
        random = new Random(seed);
    }

   
    public Matrix random(int rows, int cols) {

        Matrix matrix = new Matrix(rows, cols);

        for (int i = 0; i < rows; i++) {

            for (int j = 0; j < cols; j++) {

                double value = random.nextDouble() * 100;

                matrix.set(i, j, value);
            }
        }

        return matrix;
    }
}
