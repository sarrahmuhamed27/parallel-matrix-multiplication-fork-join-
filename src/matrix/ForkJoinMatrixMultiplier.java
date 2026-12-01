package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinMatrixMultiplier implements MatrixMultiplier {
    private final ForkJoinPool pool;
    private final int threshold;

    public ForkJoinMatrixMultiplier(int parallelism, int threshold) {
        if (parallelism <= 0 || threshold <= 0) {
            throw new IllegalArgumentException(
                "Parallelism and threshold must be positive"
            );
        }
        this.threshold = threshold;
        this.pool = new ForkJoinPool(parallelism);
    }


    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Matrices cannot be null");
        }

        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException(
                "Matrices cannot be multiplied: incompatible dimensions"
            );
        }

        Matrix result = new Matrix(a.getRowCount(), b.getColCount());

        MultiplyTask rootTask = new MultiplyTask(a, b, result, 0, a.getRowCount());
        pool.invoke(rootTask);

        return result;
    }


    public void shutdown() {
        pool.shutdown();
    }


    @Override
    public String getName() {
        return "ForkJoin-Rows";
    }



private class MultiplyTask extends RecursiveTask<Void> {
        private final Matrix a;
        private final Matrix b;
        private final Matrix result;
        private final int startRow;
        private final int endRow;

        public MultiplyTask(Matrix a, Matrix b, Matrix result, int startRow, int endRow) {
            this.a = a;
            this.b = b;
            this.result = result;
            this.startRow = startRow;
            this.endRow = endRow;
        }


        @Override
        protected Void compute() {
            int rowCount = endRow - startRow;

            if (rowCount <= threshold) {
                // Base Case
                for (int i = startRow; i < endRow; i++) {
                    for (int j = 0; j < b.getColCount(); j++) {
                        double sum = 0;
                        for (int k = 0; k < a.getColCount(); k++) {
                            sum += a.get(i, k) * b.get(k, j);
                        }
                        result.set(i, j, sum);
                    }
                }
            } else {
                // Recursive Case
                int mid = startRow + (rowCount / 2);

                MultiplyTask topTask = new MultiplyTask(a, b, result, startRow, mid);
                MultiplyTask bottomTask = new MultiplyTask(a, b, result, mid, endRow);

                topTask.fork();
                bottomTask.compute();
                topTask.join();
            }

            return null;
        }
    }
}
