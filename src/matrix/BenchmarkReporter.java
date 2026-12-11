package matrix;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class BenchmarkReporter {

    public record Row(int size, String algorithm, double avgMs, double medianMs, double speedup, boolean correct) {
        public Row {
            if (size <= 0) {
                throw new IllegalArgumentException("Matrix size must be positive: " + size);
            }
            if (algorithm == null || algorithm.isBlank()) {
                throw new IllegalArgumentException("Algorithm name cannot be null or blank.");
            }
            if (!Double.isFinite(avgMs) || avgMs < 0.0) {
                throw new IllegalArgumentException("Average time must be finite and non-negative: " + avgMs);
            }
            if (!Double.isFinite(medianMs) || medianMs < 0.0) {
                throw new IllegalArgumentException("Median time must be finite and non-negative: " + medianMs);
            }
            if (!Double.isFinite(speedup) || speedup < 0.0) {
                throw new IllegalArgumentException("Speedup must be finite and non-negative: " + speedup);
            }
        }
    }

    private final List<Row> rows = new ArrayList<>();

    public void add(Row row) {
        if (row == null) {
            throw new IllegalArgumentException("Row cannot be null.");
        }
        rows.add(row);
    }

    public List<Row> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public String formatTable() {
        if (rows.isEmpty()) {
            return "No benchmark results recorded.\n";
        }

        int algoWidth = "Algorithm".length();
        for (Row row : rows) {
            algoWidth = Math.max(algoWidth, row.algorithm().length());
        }
        algoWidth = Math.max(algoWidth, 28) + 2;

        String headerFmt = "%-10s %-" + algoWidth + "s %15s %14s %10s %9s%n";
        String rowFmt    = "%-10s %-" + algoWidth + "s %15.3f %14.3f %9.2fx %9s%n";

        int totalWidth = 10 + 1 + algoWidth + 1 + 15 + 1 + 14 + 1 + 10 + 1 + 9;
        String separator = "-".repeat(totalWidth);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, headerFmt,
                "Size", "Algorithm", "Median (ms)", "Avg time (ms)", "Speedup", "Correct"));
        sb.append(separator).append(System.lineSeparator());

        Integer previousSize = null;
        for (Row row : rows) {
            if (previousSize != null && !previousSize.equals(row.size())) {
                sb.append(separator).append(System.lineSeparator());
            }
            previousSize = row.size();

            String sizeLabel = row.size() + "x" + row.size();
            String correctLabel = row.correct() ? "yes" : "NO";

            sb.append(String.format(Locale.US, rowFmt,
                    sizeLabel,
                    row.algorithm(),
                    row.medianMs(),
                    row.avgMs(),
                    row.speedup(),
                    correctLabel));
        }

        return sb.toString();
    }

    public void printTable() {
        System.out.print(formatTable());
    }

    public void saveCsv(String path) throws IOException {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("CSV file path cannot be null or blank.");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(path), StandardCharsets.UTF_8)) {
            writer.write("size,algorithm,median_ms,avg_ms,speedup,correct");
            writer.newLine();

            for (Row row : rows) {
                writer.write(String.format(Locale.US, "%d,%s,%.4f,%.4f,%.4f,%s",
                        row.size(),
                        csvEscape(row.algorithm()),
                        row.medianMs(),
                        row.avgMs(),
                        row.speedup(),
                        row.correct() ? "yes" : "no"));
                writer.newLine();
            }
        }
    }

    private static String csvEscape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}