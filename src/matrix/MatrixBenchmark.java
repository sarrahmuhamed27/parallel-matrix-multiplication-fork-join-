package matrix;

/**
 * Generates random matrices, runs each multiplier several times and reports
 * average runtime + speedup (sequential time / parallel time).
 * OWNER: Person 5
 *
 * Planned usage: java matrix.MatrixBenchmark [sizes] [runs] [threads] [threshold]
 *   sizes     comma separated, default 256,512,1024
 *   runs      measured runs per algorithm
 *   threads   pool size, default = available processors
 *   threshold row count / block side
 */
public class MatrixBenchmark {

    public MatrixBenchmark(int runs, int threads, int threshold) {
        // TODO (Person 5): store the settings and create a BenchmarkReporter
    }

    public BenchmarkReporter getReporter() {
        // TODO (Person 5)
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * TODO (Person 5): for each size:
     *  1. generate A and B (MatrixGenerator, fixed seed)
     *  2. compute the sequential result as the reference
     *  3. measure Sequential, ForkJoin-Rows, ForkJoin-Blocks
     *  4. check parallel result == reference (Matrix.approxEquals)
     *  5. add a BenchmarkReporter.Row (speedup = sequentialMs / parallelMs)
     *  Don't forget to shutdown() the pools at the end.
     */
    public void runAll(int[] sizes) {
        // TODO
    }

    /**
     * TODO (Person 5): one warm-up run (the JVM needs to warm up), then 'runs' timed runs
     * using System.nanoTime(); return the AVERAGE in milliseconds.
     */
    private double measure(MatrixMultiplier m, Matrix a, Matrix b) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Person 5): quick hand-checked 2x2 test + invalid-dimension test, print PASS/FAIL. */
    static void sanityCheck() {
        // TODO
    }

    /** TODO (Person 5): parse args, call sanityCheck(), runAll(), printTable(), saveCsv("results.csv"). */
    public static void main(String[] args) throws Exception {
        System.out.println("MatrixBenchmark: not implemented yet (Person 5).");
    }
}
