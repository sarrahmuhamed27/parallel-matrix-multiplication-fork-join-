package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class BlockForkJoinMatrixMultiplier implements MatrixMultiplier {

    public BlockForkJoinMatrixMultiplier(int parallelism, int threshold) {
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {

        throw new UnsupportedOperationException("TODO");
    }

    public void shutdown() {
    }

    @Override
    public String getName() {
        return "ForkJoin-Blocks";
    }

    private class BlockTask extends RecursiveTask<Void> {
        @Override
        protected Void compute() {
            return null;
        }
    }
}
