package matrix;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MatrixBenchmark {

    private static final long BASE_SEED = 42L;
    private static final double EPS = 1e-6;

    
    private static volatile double blackhole;

    public static double getBlackhole() {
        return blackhole;
    }

    private final int runs;
    private final int threads;
    private final int threshold;
    private final BenchmarkReporter reporter;
    private Matrix lastResult;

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

                
                double seqMs = measure(sequential, a, b);
                Matrix expected = lastResult;
                reporter.add(new BenchmarkReporter.Row(
                        size, sequential.getName(), seqMs, 1.0, true
                ));

                
                for (MatrixMultiplier multiplier : parallelMultipliers) {
                    double parMs = measure(multiplier, a, b);
                    boolean correct = expected.approxEquals(lastResult, EPS);
                    double speedup = (parMs > 0.0) ? (seqMs / parMs) : 0.0;

                    reporter.add(new BenchmarkReporter.Row(
                            size, multiplier.getName(), parMs, speedup, correct
                    ));
                }
            }
        }
    }

    private double measure(MatrixMultiplier m, Matrix a, Matrix b) {
        
        Matrix warm = m.multiply(a, b);
        blackhole += warm.get(0, 0);

        long totalNanos = 0L;
        Matrix result = null;

        for (int r = 0; r < runs; r++) {
            long start = System.nanoTime();
            result = m.multiply(a, b);
            long end = System.nanoTime();

            totalNanos += (end - start);
            blackhole += result.get(0, 0);
        }
        

        this.lastResult = result;
        return (totalNanos / (double) runs) / 1_000_000.0;
    }

    static void sanityCheck() {
        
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

        
        boolean invalidPassed = false;
        Matrix m1 = new Matrix(2, 3);
        Matrix m2 = new Matrix(2, 3);
        try (MatrixMultiplier invalidMultiplier = new SequentialMatrixMultiplier()) {
            invalidMultiplier.multiply(m1, m2);
        } catch (IllegalArgumentException ex) {
            invalidPassed = true;
        }

        System.out.println("Sanity Check 2 (invalid dimensions): " + (invalidPassed ? "PASS" : "FAIL"));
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
        int runs = 5;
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

        sanityCheck();
        System.out.println();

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
    }
}