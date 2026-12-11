package matrix;

import java.util.Random;

/**
 * Randomized stress test: compares every multiplier against a simple, independent
 * "textbook" triple loop on thousands of random shapes / thresholds / thread counts.
 * Run:  java -cp out matrix.StressTest
 */
public class StressTest {

    // Independent reference: plain C[i][j] = sum over k of A[i][k] * B[k][j] (no shared code).
    static Matrix reference(Matrix a, Matrix b) {
        int m = a.getRowCount(), n = a.getColCount(), p = b.getColCount();
        Matrix c = new Matrix(m, p);
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < p; j++) {
                double sum = 0.0;
                for (int k = 0; k < n; k++) {
                    sum += a.get(i, k) * b.get(k, j);
                }
                c.set(i, j, sum);
            }
        }
        return c;
    }

    static Matrix integers(Random rnd, int rows, int cols) {
        Matrix m = new Matrix(rows, cols);
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                m.set(i, j, rnd.nextInt(21) - 10); // -10..10, results are exact in double
        return m;
    }

    public static void main(String[] args) {
        Random rnd = new Random(12345);
        int trials = 4000;
        int failures = 0;

        for (int t = 0; t < trials; t++) {
            int m = 1 + rnd.nextInt(70);
            int n = 1 + rnd.nextInt(70);
            int p = 1 + rnd.nextInt(70);
            int threads = 1 + rnd.nextInt(6);
            int thr = 1 + rnd.nextInt(25);
            int colThr = 1 + rnd.nextInt(25);

            boolean useInts = (t % 2 == 0);
            Matrix a, b;
            if (useInts) {
                a = integers(rnd, m, n);
                b = integers(rnd, n, p);
            } else {
                MatrixGenerator g = new MatrixGenerator(rnd.nextLong());
                a = g.random(m, n);
                b = g.random(n, p);
            }
            Matrix expected = reference(a, b);

            try (MatrixMultiplier seq = new SequentialMatrixMultiplier();
                 MatrixMultiplier rows = new ForkJoinMatrixMultiplier(threads, thr);
                 MatrixMultiplier blocks = new BlockForkJoinMatrixMultiplier(threads, thr, colThr)) {

                // tolerance 0 for integer data = EXACT equality
                double eps = useInts ? 0.0 : 1e-9;
                boolean ok = expected.approxEquals(seq.multiply(a, b), eps)
                        && expected.approxEquals(rows.multiply(a, b), eps)
                        && expected.approxEquals(blocks.multiply(a, b), eps);
                if (!ok) {
                    failures++;
                    System.out.printf("FAIL trial %d: %dx%d * %dx%d threads=%d thr=%d colThr=%d%n",
                            t, m, n, n, p, threads, thr, colThr);
                }
            }
        }
        System.out.println("Random shapes/thresholds: " + (trials - failures) + "/" + trials + " passed");

        // Race-condition hunt: same multiplication 300 times with many tiny tasks.
        MatrixGenerator g = new MatrixGenerator(99);
        Matrix a = g.random(90, 70), b = g.random(70, 110);
        Matrix expected = reference(a, b);
        int raceFailures = 0;
        try (MatrixMultiplier rows = new ForkJoinMatrixMultiplier(8, 1);
             MatrixMultiplier blocks = new BlockForkJoinMatrixMultiplier(8, 1, 1)) {
            for (int r = 0; r < 300; r++) {
                if (!expected.approxEquals(rows.multiply(a, b), 1e-9)) raceFailures++;
                if (!expected.approxEquals(blocks.multiply(a, b), 1e-9)) raceFailures++;
            }
        }
        System.out.println("Repeated runs (race check): " + (600 - raceFailures) + "/600 passed");

        // Invalid input must throw IllegalArgumentException
        int badOk = 0, badTotal = 0;
        try (MatrixMultiplier seq = new SequentialMatrixMultiplier();
             MatrixMultiplier rows = new ForkJoinMatrixMultiplier(2, 4);
             MatrixMultiplier blocks = new BlockForkJoinMatrixMultiplier(2, 4)) {
            for (MatrixMultiplier mm : new MatrixMultiplier[] {seq, rows, blocks}) {
                badTotal += 2;
                try { mm.multiply(new Matrix(2, 3), new Matrix(2, 3)); } catch (IllegalArgumentException e) { badOk++; }
                try { mm.multiply(null, new Matrix(2, 2)); } catch (IllegalArgumentException e) { badOk++; }
            }
        }
        System.out.println("Invalid inputs rejected: " + badOk + "/" + badTotal);

        boolean all = failures == 0 && raceFailures == 0 && badOk == badTotal;
        System.out.println(all ? "ALL STRESS TESTS PASSED" : "SOME STRESS TESTS FAILED");
        System.exit(all ? 0 : 1);
    }
}