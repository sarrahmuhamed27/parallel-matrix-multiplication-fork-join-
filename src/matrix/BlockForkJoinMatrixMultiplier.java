package matrix;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Parallel multiplication, BLOCK-based decomposition (bonus +2).
 * OWNER: Person 4
 *
 * Idea: a task owns a rectangular block of C (rows [r0,r1) x cols [c0,c1)).
 * While the block's larger side is bigger than 'threshold', split it in half along that side.
 * Leaf blocks are computed directly (loop over k for just that block).
 *
 * IMPORTANT: agree with Person 3 on what 'threshold' means so the comparison is fair.
 *
 * TODO (Person 4):
 *  - Fields: ForkJoinPool pool, int threshold, int parallelism.
 */
public class BlockForkJoinMatrixMultiplier implements MatrixMultiplier {

    public BlockForkJoinMatrixMultiplier(int parallelism, int threshold) {
        // TODO
    }

    /** TODO (Person 4): validate, create C, run BlockTask on the whole matrix, return C. */
    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Person 4): shut the pool down. */
    public void shutdown() {
        // TODO
    }

    /** TODO (Person 4): e.g. "ForkJoin-Blocks(t=8,thr=32)". */
    @Override
    public String getName() {
        return "ForkJoin-Blocks";
    }

    /**
     * TODO (Person 4): fields a, b, c, r0, r1, c0, c1.
     * compute(): if both sides <= threshold -> computeBlock(); else split the larger side,
     * first.fork(), second.compute(), first.join().
     */
    private class BlockTask extends RecursiveTask<Void> {
        @Override
        protected Void compute() {
            // TODO
            return null;
        }
    }
}
