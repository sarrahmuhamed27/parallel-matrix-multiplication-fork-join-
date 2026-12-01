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

        int m = a.getRowCount();
        int n = a.getColCount();
        int p = b.getColCount();

        Matrix result = new Matrix(m, p);
        MultiplyTask rootTask = new MultiplyTask(a, b, result, 0, m, n, p, threshold);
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
        private final Matrix c;
        private final int lo;
        private final int hi;
        private final int n;
        private final int p;
        private final int threshold;

        MultiplyTask(Matrix a, Matrix b, Matrix c,
                     int lo, int hi, int n, int p, int threshold) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.lo = lo;
            this.hi = hi;
            this.n = n;
            this.p = p;
            this.threshold = threshold;
        }

        @Override
        protected Void compute() {
            int rowCount = hi - lo;

            if (rowCount <= threshold) {
                for (int i = lo; i < hi; i++) {
                    SequentialMatrixMultiplier.computeRow(a, b, c, i, n, p);
                }
                return null;
            }

            int mid = lo + (rowCount >>> 1);
            MultiplyTask left = new MultiplyTask(a, b, c, lo, mid, n, p, threshold);
            MultiplyTask right = new MultiplyTask(a, b, c, mid, hi, n, p, threshold);

            left.fork();
            right.compute();
            left.join();

            return null;
        }
    }
}