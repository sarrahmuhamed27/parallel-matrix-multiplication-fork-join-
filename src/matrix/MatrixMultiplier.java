package matrix;

public interface MatrixMultiplier extends AutoCloseable {

    Matrix multiply(Matrix a, Matrix b);

    String getName();

    default void shutdown() {
       
    }

    @Override
    default void close() {
        shutdown();
    }
}