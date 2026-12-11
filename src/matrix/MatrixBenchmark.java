package matrix;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MatrixBenchmark {

    private static final long BASE_SEED = 42L;
    private static final double EPS = 1e-9;

    // Warm-up: run until BOTH conditions are true, so the JIT compiler finishes optimizing
    // before we start the stopwatch (this was the cause of the impossible 8x speedup on 4 cores).
    private static final int MIN_WARMUP_RUNS = 3;
    private static final int MAX_WARMUP_RUNS = 50;
    private static final long MIN_WARMUP_NANOS = 400_000_000L; // 0.4 second

    
    private static volatile double blackhole;

    public static double getBlackhole() {
        return blackhole;
    }

    private final int runs;
    private final int threads;
    private final int threshold;
    private final BenchmarkReporter reporter;
    private Matrix lastResult;

    /** Average and median time of the measured runs (both in milliseconds). */
    private record Timing(double avgMs, double medianMs) { }

    public MatrixBenchmark(int runs, int threads, int threshold) {
        if (runs <= 0) {
            throw new IllegalArgumentException("Runs must be positive: " + runs);
        }
        if (threads <= 0) {
            throw new IllegalArgumentException("Threads must be positive: " + threads);
        }
        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be positive: " + threshold);
        }

        this.runs = runs;
        this.threads = threads;
        this.threshold = threshold;
        this.reporter = new BenchmarkReporter();
    }

    public BenchmarkReporter getReporter() {
        return reporter;
    }

    public void runAll(int[] sizes) {
        if (sizes == null || sizes.length == 0) {
            throw new IllegalArgumentException("Sizes array cannot be null or empty.");
        }

        for (int size : sizes) {
            if (size <= 0) {
                throw new IllegalArgumentException("Matrix size must be positive: " + size);
            }
        }

        try (MatrixMultiplier sequential = new SequentialMatrixMultiplier();
             MatrixMultiplier forkJoinRows = new ForkJoinMatrixMultiplier(threads, threshold);
             MatrixMultiplier forkJoinBlocks = new BlockForkJoinMatrixMultiplier(threads, threshold)) {

            List<MatrixMultiplier> parallelMultipliers = List.of(forkJoinRows, forkJoinBlocks);

            for (int size : sizes) {
                MatrixGenerator generator = new MatrixGenerator(BASE_SEED + size);
                Matrix a = generator.random(size, size);
                Matrix b = generator.random(size, size);

                
                Timing seq = measure(sequential, a, b);
                Matrix expected = lastResult;
                reporter.add(new BenchmarkReporter.Row(
                        size, sequential.getName(), seq.avgMs(), seq.medianMs(), 1.0, true
                ));

                for (MatrixMultiplier multiplier : parallelMultipliers) {
                    Timing par = measure(multiplier, a, b);
                    boolean correct = expected.approxEquals(lastResult, EPS);
                    // Speedup uses the MEDIAN: one slow run (GC, other programs) cannot ruin it.
                    double speedup = (par.medianMs() > 0.0) ? (seq.medianMs() / par.medianMs()) : 0.0;

                    reporter.add(new BenchmarkReporter.Row(
                            size, multiplier.getName(), par.avgMs(), par.medianMs(), speedup, correct
                    ));
                }
            }
        }
    }

    private Timing measure(MatrixMultiplier m, Matrix a, Matrix b) {
        // 1) Warm-up (not timed): lets the JVM compile the hot loops.
        long warmStart = System.nanoTime();
        int warmRuns = 0;
        while (warmRuns < MIN_WARMUP_RUNS
                || (warmRuns < MAX_WARMUP_RUNS && System.nanoTime() - warmStart < MIN_WARMUP_NANOS)) {
            blackhole += m.multiply(a, b).get(0, 0);
            warmRuns++;
        }

        // 2) Clean the heap so a garbage collection does not hit the middle of a timed run.
        System.gc();

        // 3) Timed runs: keep every run time so we can compute the median.
        double[] times = new double[runs];
        Matrix result = null;
        for (int r = 0; r < runs; r++) {
            long start = System.nanoTime();
            result = m.multiply(a, b);
            long end = System.nanoTime();

            times[r] = (end - start) / 1_000_000.0;
            blackhole += result.get(0, 0);
        }

        this.lastResult = result;

        double sum = 0.0;
        for (double t : times) {
            sum += t;
        }
        double[] sorted = times.clone();
        Arrays.sort(sorted);
        double median = (runs % 2 == 1)
                ? sorted[runs / 2]
                : (sorted[runs / 2 - 1] + sorted[runs / 2]) / 2.0;

        return new Timing(sum / runs, median);
    }

    private static boolean sameAsSequential(Matrix a, Matrix b) {
        // thresholds 1 and 3 force many tiny tasks, so the splitting code is really tested
        try (MatrixMultiplier seq = new SequentialMatrixMultiplier();
             MatrixMultiplier rows1 = new ForkJoinMatrixMultiplier(2, 1);
             MatrixMultiplier rows3 = new ForkJoinMatrixMultiplier(3, 3);
             MatrixMultiplier blocks1 = new BlockForkJoinMatrixMultiplier(2, 1, 1);
             MatrixMultiplier blocks3 = new BlockForkJoinMatrixMultiplier(3, 3, 2)) {

            Matrix expected = seq.multiply(a, b);
            return expected.approxEquals(rows1.multiply(a, b), EPS)
                    && expected.approxEquals(rows3.multiply(a, b), EPS)
                    && expected.approxEquals(blocks1.multiply(a, b), EPS)
                    && expected.approxEquals(blocks3.multiply(a, b), EPS);
        }
    }

    static void sanityCheck() {
        // Check 1: known 2x2 answer (calculated by hand)
        Matrix a = new Matrix(new double[][] {
            {1, 2},
            {3, 4}
        });
        Matrix b = new Matrix(new double[][] {
            {5, 6},
            {7, 8}
        });
        Matrix expected = new Matrix(new double[][] {
            {19, 22},
            {43, 50}
        });

        boolean mathPassed;
        try (MatrixMultiplier seq = new SequentialMatrixMultiplier();
             MatrixMultiplier rows = new ForkJoinMatrixMultiplier(2, 1);
             MatrixMultiplier blocks = new BlockForkJoinMatrixMultiplier(2, 1)) {

            mathPassed = seq.multiply(a, b).approxEquals(expected, EPS)
                    && rows.multiply(a, b).approxEquals(expected, EPS)
                    && blocks.multiply(a, b).approxEquals(expected, EPS);
        }
        System.out.println("Sanity Check 1 (2x2 multiplication): " + (mathPassed ? "PASS" : "FAIL"));

        // Check 2: invalid dimensions must throw IllegalArgumentException
        boolean invalidPassed = false;
        Matrix m1 = new Matrix(2, 3);
        Matrix m2 = new Matrix(2, 3);
        try (MatrixMultiplier invalidMultiplier = new SequentialMatrixMultiplier()) {
            invalidMultiplier.multiply(m1, m2);
        } catch (IllegalArgumentException ex) {
            invalidPassed = true;
        }
        System.out.println("Sanity Check 2 (invalid dimensions): " + (invalidPassed ? "PASS" : "FAIL"));

        // Check 3: random square and NON-square shapes, sequential == parallel
        MatrixGenerator gen = new MatrixGenerator(7);
        int[][] shapes = { {3, 3}, {5, 2}, {7, 13}, {40, 25}, {64, 64}, {100, 37} };
        boolean shapesPassed = true;
        for (int[] s : shapes) {
            int rowsA = s[0];
            int inner = s[1];
            int colsB = (rowsA % 5) + 4;
            shapesPassed &= sameAsSequential(gen.random(rowsA, inner), gen.random(inner, colsB));
        }
        System.out.println("Sanity Check 3 (random non-square shapes): " + (shapesPassed ? "PASS" : "FAIL"));

        // Check 4: edge cases - 1xN * Nx1, Nx1 * 1xN, 1x1, identity, zero matrix
        Matrix rowVec = gen.random(1, 9);
        Matrix colVec = gen.random(9, 1);
        boolean edgePassed = sameAsSequential(rowVec, colVec)
                && sameAsSequential(colVec, rowVec)
                && sameAsSequential(gen.random(1, 1), gen.random(1, 1));

        Matrix square = gen.random(20, 20);
        try (MatrixMultiplier seq = new SequentialMatrixMultiplier();
             MatrixMultiplier blocks = new BlockForkJoinMatrixMultiplier(2, 1, 1)) {
            // A * I must equal A exactly
            edgePassed &= seq.multiply(square, Matrix.identity(20)).approxEquals(square, EPS);
            edgePassed &= blocks.multiply(square, Matrix.identity(20)).approxEquals(square, EPS);
            // A * 0 must be the zero matrix
            Matrix zero = new Matrix(20, 20);
            edgePassed &= blocks.multiply(square, zero).approxEquals(zero, EPS);
        }
        System.out.println("Sanity Check 4 (1xN, Nx1, identity, zero): " + (edgePassed ? "PASS" : "FAIL"));

        // Check 5: getRow() returns a copy, so changing it must NOT change the matrix
        Matrix probe = new Matrix(new double[][] { {1, 2}, {3, 4} });
        probe.getRow(0)[0] = 999;
        boolean encapsulationPassed = probe.get(0, 0) == 1.0;
        System.out.println("Sanity Check 5 (getRow encapsulation): " + (encapsulationPassed ? "PASS" : "FAIL"));
    }

    private static int[] parseSizes(String arg) {
        String[] parts = arg.split(",");
        int[] sizes = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            sizes[i] = Integer.parseInt(parts[i].trim());
        }
        return sizes;
    }

    public static void main(String[] args) throws Exception {
        int[] sizes = {256, 512, 1024};
        int runs = 10;
        int threads = Runtime.getRuntime().availableProcessors();
        int threshold = 32;

        if (args.length >= 1) {
            sizes = parseSizes(args[0]);
        }
        if (args.length >= 2) {
            runs = Integer.parseInt(args[1]);
        }
        if (args.length >= 3) {
            threads = Integer.parseInt(args[2]);
        }
        if (args.length >= 4) {
            threshold = Integer.parseInt(args[3]);
        }

        System.out.printf(Locale.US,
                "Environment: Java %s | OS: %s | Available Cores: %d%n",
                System.getProperty("java.version"),
                System.getProperty("os.name"),
                Runtime.getRuntime().availableProcessors());
        System.out.printf(Locale.US,
                "Config: sizes=%s | runs=%d | threads=%d | threshold=%d%n%n",
                Arrays.toString(sizes), runs, threads, threshold);

        // NOTE: the sanity checks run AFTER the timing, on purpose. They call the multipliers with
        // tiny tasks (1x1 tiles); if they ran first, the JIT compiler would optimize the hot loops
        // for those tiny sizes and the real benchmark would measure slower, misleading code.
        MatrixBenchmark benchmark = new MatrixBenchmark(runs, threads, threshold);
        benchmark.runAll(sizes);

        BenchmarkReporter reporter = benchmark.getReporter();
        reporter.printTable();

        String csvPath = "results.csv";
        try {
            reporter.saveCsv(csvPath);
            System.out.println("\nResults saved to " + csvPath);
        } catch (IOException e) {
            System.err.println("Failed to save CSV: " + e.getMessage());
            throw e;
        }

        System.out.println();
        sanityCheck();
    }
}