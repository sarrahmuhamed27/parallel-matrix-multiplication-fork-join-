package matrix;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MatrixGUI extends JFrame {

    public MatrixGUI() {
        super("Parallel Matrix Multiplication");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
    }

    private void runBenchmark() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MatrixGUI().setVisible(true));
    }
}
