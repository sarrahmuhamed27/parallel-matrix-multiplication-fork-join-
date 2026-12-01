package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class BlockForkJoinMatrixMultiplier implements MatrixMultiplier {

    private final ForkJoinPool pool;
    private final int parallelism;
    private final int threshold;

    public BlockForkJoinMatrixMultiplier(int parallelism, int threshold) {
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
        if (a == null || b == null) {
            throw new IllegalArgumentException("Input matrices cannot be null.");
        }
        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException(
                "Incompatible dimensions: A is " + a.getRowCount() + "x" + a.getColCount()
                + " and B is " + b.getRowCount() + "x" + b.getColCount()
            );
        }

        Matrix result = new Matrix(a.getRowCount(), b.getColCount());

        pool.invoke(new BlockTask(
            a, b, result,
            0, a.getRowCount(),
            0, b.getColCount()
        ));

        return result;
    }

    public void shutdown() {
        pool.shutdown();
    }

    @Override
    public String getName() {
        return "ForkJoin-Blocks(t=" + parallelism + ",thr=" + threshold + ")";
    }

    private class BlockTask extends RecursiveTask<Void> {

        private final Matrix a;
        private final Matrix b;
        private final Matrix c;
        private final int r0, r1;
        private final int c0, c1;

        BlockTask(Matrix a, Matrix b, Matrix c, int r0, int r1, int c0, int c1) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.r0 = r0;
            this.r1 = r1;
            this.c0 = c0;
            this.c1 = c1;
        }

        @Override
        protected Void compute() {
            int height = r1 - r0;
            int width = c1 - c0;

            
            if (height <= threshold && width <= threshold) {
                computeBlock();
                return null;
            }

            BlockTask first;
            BlockTask second;

           
            if (height >= width) {
                int mid = r0 + height / 2;
                first = new BlockTask(a, b, c, r0, mid, c0, c1);
                second = new BlockTask(a, b, c, mid, r1, c0, c1);
            } else {
                int mid = c0 + width / 2;
                first = new BlockTask(a, b, c, r0, r1, c0, mid);
                second = new BlockTask(a, b, c, r0, r1, mid, c1);
            }

            first.fork();
            second.compute();
            first.join();

            return null;
        }

        private void computeBlock() {
            int n = a.getColCount();
            
            for (int i = r0; i < r1; i++) {
                double[] aRow = a.getRow(i);
                double[] cRow = c.getRow(i);
                for (int k = 0; k < n; k++) {
                    double aik = aRow[k];
                    double[] bRow = b.getRow(k);
                    for (int j = c0; j < c1; j++) {
                        cRow[j] += aik * bRow[j];
                    }
                }
            }
        }
    }
}