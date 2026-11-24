package matrix;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Prints result tables and saves them as CSV.
 * OWNER: Person 2
 */
public class BenchmarkReporter {

    /** One line of results. (Shared data shape: Person 5 and Person 6 depend on it.) */
    public record Row(int size, String algorithm, double avgMillis, double speedup, boolean correct) {}

    private final List<Row> rows = new ArrayList<>();

    public void add(Row row) {
        rows.add(row);
    }

    public List<Row> getRows() {
        return rows;
    }

    /**
     * TODO (Person 2): print a nice aligned table to System.out:
     * Size | Algorithm | Avg time(ms) | Speedup | Correct
     */
    public void printTable() {
        // TODO
    }

    /**
     * TODO (Person 2): write a CSV file with header
     * size,algorithm,avg_ms,speedup,correct
     */
    public void saveCsv(Path file) throws IOException {
        // TODO
    }
}
