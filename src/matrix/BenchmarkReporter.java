package matrix;
//sss
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BenchmarkReporter {

    public record Row(int size, String algorithm, double avgMillis, double speedup, boolean correct) {}

    private final List<Row> rows = new ArrayList<>();

    public void add(Row row) {
        rows.add(row);
    }

    public List<Row> getRows() {
        return rows;
    }

    public void printTable() {
    }

    public void saveCsv(Path file) throws IOException {

    }
}
