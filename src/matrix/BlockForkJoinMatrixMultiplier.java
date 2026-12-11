package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class BlockForkJoinMatrixMultiplier implements MatrixMultiplier {

    private final ForkJoinPool pool;
    private final int parallelism;
    private final int threshold;
    private final int colThreshold;

    /**
     * Minimum tile width (in columns). A tile that is only 32 columns wide gives an inner loop
     * of just 32 iterations, so loop overhead and task overhead dominate the real work.
     */
    static final int DEFAULT_MIN_TILE_WIDTH = 128;

    public BlockForkJoinMatrixMultiplier(int parallelism, int threshold) {
        this(parallelism, threshold, Math.max(threshold, DEFAULT_MIN_TILE_WIDTH));
    }

    public BlockForkJoinMatrixMultiplier(int parallelism, int threshold, int colThreshold) {
        if (parallelism <= 0) {
            throw new IllegalArgumentException("Parallelism must be positive: " + parallelism);
        }
        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be positive: " + threshold);
        }

        if (colThreshold <= 0) {
            throw new IllegalArgumentException("Column threshold must be positive: " + colThreshold);
        }

        this.parallelism = parallelism;
        this.threshold = threshold;
        this.colThreshold = colThreshold;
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
        BlockTask rootTask = new BlockTask(a, b, result, 0, m, 0, p, n, threshold, colThreshold);
        pool.invoke(rootTask);

        return result;
    }

    @Override
    public void shutdown() {
        pool.shutdown();
    }

    @Override
    public String getName() {
        return "ForkJoin-Blocks(t=" + parallelism + ",thr=" + threshold + "x" + colThreshold + ")";
    }

    private static final class BlockTask extends RecursiveTask<Void> {

        private final Matrix a;
        private final Matrix b;
        private final Matrix c;
        private final int r0;
        private final int r1;
        private final int c0;
        private final int c1;
        private final int n;
        private final int threshold;
        private final int colThreshold;

        BlockTask(Matrix a, Matrix b, Matrix c,
                  int r0, int r1, int c0, int c1,
                  int n, int threshold, int colThreshold) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.r0 = r0;
            this.r1 = r1;
            this.c0 = c0;
            this.c1 = c1;
            this.n = n;
            this.threshold = threshold;
            this.colThreshold = colThreshold;
        }

        @Override
        protected Void compute() {
            int height = r1 - r0;
            int width = c1 - c0;

            boolean canSplitRows = height > threshold;
            boolean canSplitCols = width > colThreshold;

            if (!canSplitRows && !canSplitCols) {
                computeBlock();
                return null;
            }

            // Split the dimension that is "more too big" compared with its own threshold.
            boolean splitRows = canSplitRows
                    && (!canSplitCols || (long) height * colThreshold >= (long) width * threshold);

            BlockTask first;
            BlockTask second;

            if (splitRows) {
                int mid = r0 + (height >>> 1);
                first = new BlockTask(a, b, c, r0, mid, c0, c1, n, threshold, colThreshold);
                second = new BlockTask(a, b, c, mid, r1, c0, c1, n, threshold, colThreshold);
            } else {
                int mid = c0 + (width >>> 1);
                first = new BlockTask(a, b, c, r0, r1, c0, mid, n, threshold, colThreshold);
                second = new BlockTask(a, b, c, r0, r1, mid, c1, n, threshold, colThreshold);
            }

            first.fork();
            second.compute();
            first.join();

            return null;
        }

        private void computeBlock() {
            for (int i = r0; i < r1; i++) {
                double[] aRow = a.rawRow(i);
                double[] cRow = c.rawRow(i);
                for (int k = 0; k < n; k++) {
                    double aik = aRow[k];
                    double[] bRow = b.rawRow(k);
                    for (int j = c0; j < c1; j++) {
                        cRow[j] += aik * bRow[j];
                    }
                }
            }
        }
    }
}