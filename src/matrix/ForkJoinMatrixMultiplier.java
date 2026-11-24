package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Parallel multiplication, ROW-RANGE decomposition.
 * OWNER: Person 3
 *
 * Idea: a task owns rows [lo, hi) of C. If it has more than 'threshold' rows it splits
 * in half, forks one half, computes the other half itself, then joins.
 *
 * TODO (Person 3):
 *  - Fields: ForkJoinPool pool, int threshold, int parallelism.
 *  - Constructor: reject non-positive values, create the pool with 'parallelism' threads.
 */
public class ForkJoinMatrixMultiplier implements MatrixMultiplier {

    public ForkJoinMatrixMultiplier(int parallelism, int threshold) {
        // TODO
    }

    /** TODO (Person 3): validate, create C, run MultiplyTask on the pool (pool.invoke), return C. */
    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Person 3): shut the pool down. */
    public void shutdown() {
        // TODO
    }

    /** TODO (Person 3): e.g. "ForkJoin-Rows(t=8,thr=32)" so tables show the settings. */
    @Override
    public String getName() {
        return "ForkJoin-Rows";
    }

    /**
     * The recursive task.
     * TODO (Person 3): fields a, b, c, lo, hi.
     * compute(): if (hi - lo <= threshold) compute rows directly (use SequentialMatrixMultiplier.computeRow);
     * else split at mid, left.fork(), right.compute(), left.join().
     */
    private class MultiplyTask extends RecursiveTask<Void> {
        @Override
        protected Void compute() {
            // TODO
            return null;
        }
    }
}
