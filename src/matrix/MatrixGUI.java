package matrix;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Simple Swing window to choose size / runs / threads / threshold, run the benchmark
 * and show the results (bonus +3).
 * OWNER: Person 6
 *
 * TODO (Person 6):
 *  - Controls: size combo box, runs / threads / threshold spinners, a "Run benchmark" button,
 *    and a text area (monospaced font) for the results.
 *  - Run the benchmark in a SwingWorker so the window does not freeze.
 *  - Reuse MatrixBenchmark and BenchmarkReporter (do not copy their logic).
 *  - Bonus idea: visualize how tasks split, or draw a speedup bar chart.
 */
public class MatrixGUI extends JFrame {

    public MatrixGUI() {
        super("Parallel Matrix Multiplication");
        // TODO (Person 6): build the layout
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
    }

    /** TODO (Person 6): read the controls, run MatrixBenchmark in a SwingWorker, show the table. */
    private void runBenchmark() {
        // TODO
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MatrixGUI().setVisible(true));
    }
}
