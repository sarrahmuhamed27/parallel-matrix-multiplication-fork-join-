package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinMatrixMultiplier implements MatrixMultiplier {

    private final ForkJoinPool pool;
    private final int parallelism;
    private final int threshold;

    public ForkJoinMatrixMultiplier(int parallelism, int threshold) {
        if (parallelism <= 0) {
            throw new IllegalArgumentException("Parallelism must be positive: " + parallelism);
        }
        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be positive: " + threshold);
        }

        this.parallelism = parallelism;
        this.threshold = threshold;
        this.pool = new ForkJoinPool(parallelism);
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        SequentialMatrixMultiplier.validate(a, b);

        if (pool.isShutdown()) {
            throw new IllegalStateException("ForkJoinPool has already been shut down.");
        }

        int rowsA = a.getRowCount();
        int colsA = a.getColCount();
        int colsB = b.getColCount();

        Matrix result = new Matrix(rowsA, colsB);
        MultiplyTask rootTask = new MultiplyTask(a, b, result, 0, rowsA, colsA, colsB, threshold);
        pool.invoke(rootTask);

        return result;
    }

    @Override
    public void shutdown() {
        pool.shutdown();
    }

    @Override
    public String getName() {
        return "ForkJoin-Rows(t=" + parallelism + ",thr=" + threshold + ")";
    }

    private static final class MultiplyTask extends RecursiveTask<Void> {

        private final Matrix a;
        private final Matrix b;
        private final Matrix result;
        private final int startRow;
        private final int endRow;
        private final int colsA;
        private final int colsB;
        private final int threshold;

        MultiplyTask(Matrix a, Matrix b, Matrix result,
                     int startRow, int endRow, int colsA, int colsB, int threshold) {
            this.a = a;
            this.b = b;
            this.result = result;
            this.startRow = startRow;
            this.endRow = endRow;
            this.colsA = colsA;
            this.colsB = colsB;
            this.threshold = threshold;
        }

        @Override
        protected Void compute() {
            int rowCount = endRow - startRow;

            if (rowCount <= threshold) {
                for (int i = startRow; i < endRow; i++) {
                    SequentialMatrixMultiplier.computeRow(a, b, result, i, colsA, colsB);
                }
                return null;
            }

            int mid = startRow + (rowCount >>> 1);
            MultiplyTask topTask = new MultiplyTask(a, b, result, startRow, mid, colsA, colsB, threshold);
            MultiplyTask bottomTask = new MultiplyTask(a, b, result, mid, endRow, colsA, colsB, threshold);

            topTask.fork();
            bottomTask.compute();
            topTask.join();

            return null;
        }
    }
}