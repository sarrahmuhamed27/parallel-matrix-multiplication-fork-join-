
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class BenchmarkReporter {

    private static class BenchmarkResult {
        String algorithm;
        String strategy;
        int matrixSize;
        int threshold;
        double averageTime;

        BenchmarkResult(String algorithm, String strategy,
                        int matrixSize, int threshold,
                        double averageTime) {
            this.algorithm = algorithm;
            this.strategy = strategy;
            this.matrixSize = matrixSize;
            this.threshold = threshold;
            this.averageTime = averageTime;
        }
    }

    private final List<BenchmarkResult> results = new ArrayList<>();

    public void addResult(String algorithm, String strategy,
                          int matrixSize, int threshold,
                          double averageTime) {

        if (algorithm == null || algorithm.isBlank()) {
            throw new IllegalArgumentException("Algorithm name cannot be empty.");
        }

        if (strategy == null || strategy.isBlank()) {
            throw new IllegalArgumentException("Strategy cannot be empty.");
        }

        if (matrixSize <= 0 || threshold < 0) {
            throw new IllegalArgumentException("Invalid matrix size or threshold.");
        }

        if (!Double.isFinite(averageTime) || averageTime <= 0) {
            throw new IllegalArgumentException("Average time must be positive.");
        }

        results.add(new BenchmarkResult(
                algorithm, strategy, matrixSize, threshold, averageTime
        ));
    }

    public void printReport() {

        if (results.isEmpty()) {
            System.out.println("No benchmark results available.");
            return;
        }

        Map<Integer, List<BenchmarkResult>> grouped = new TreeMap<>();

        for (BenchmarkResult result : results) {
            grouped.computeIfAbsent(
                    result.matrixSize, k -> new ArrayList<>()
            ).add(result);
        }

        System.out.println("\n==============================================================");
        System.out.println("          MATRIX MULTIPLICATION BENCHMARK REPORT");
        System.out.println("==============================================================");
        System.out.println("Threshold Unit: Number of output cells");

        for (Map.Entry<Integer, List<BenchmarkResult>> entry
                : grouped.entrySet()) {

            List<BenchmarkResult> group = entry.getValue();

            BenchmarkResult sequential = null;

            for (BenchmarkResult result : group) {
                if (result.algorithm.equalsIgnoreCase("Sequential")) {
                    sequential = result;
                    break;
                }
            }

            group.sort(Comparator.comparingDouble(r -> r.averageTime));

            System.out.println("\nMatrix Size: "
                    + entry.getKey() + " x " + entry.getKey());

            System.out.println("--------------------------------------------------------------");

            System.out.printf("%-15s %-15s %-15s %-15s %-10s%n",
                    "Algorithm", "Strategy", "Threshold",
                    "Avg Time(ms)", "Speedup");

            System.out.println("--------------------------------------------------------------");

            for (BenchmarkResult result : group) {

                String speedup = "N/A";

                if (sequential != null) {
                    speedup = String.format("%.2fx",
                            sequential.averageTime / result.averageTime);
                }

                System.out.printf("%-15s %-15s %-15d %-15.5f %-10s%n",
                        result.algorithm,
                        result.strategy,
                        result.threshold,
                        result.averageTime,
                        speedup);
            }

            if (sequential != null) {
                BenchmarkResult fastest = group.get(0);

                System.out.println("Fastest: "
                        + fastest.algorithm + " - " + fastest.strategy);

                System.out.printf("Best Speedup: %.2fx%n",
                        sequential.averageTime / fastest.averageTime);
            } else {
                System.out.println("Sequential baseline is missing.");
            }
        }

        System.out.println("\n==============================================================");
        System.out.println("                 END OF BENCHMARK REPORT");
        System.out.println("==============================================================");
    }
}
