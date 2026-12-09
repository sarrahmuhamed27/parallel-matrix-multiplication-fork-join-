package matrix;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Swing window that runs the matrix benchmark and shows the results.
 * Left side: all the settings. Right side: summary cards, speedup chart and the table.
 * It only reads the controls and displays results; all the real work is done
 * by MatrixBenchmark and BenchmarkReporter.
 */
public class MatrixGUI extends JFrame {

    // ---- shared look (soft pink theme, edit these colors to change the look) ----
    static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    static final Color BACKGROUND = new Color(0xFF, 0xF0, 0xF5); // window background (light pink)
    static final Color CARD = new Color(0xFF, 0xFF, 0xFF);       // cards, chart, text area (white)
    static final Color GRID = new Color(0xF4, 0xC2, 0xD7);       // borders and lines (pastel pink)
    static final Color TEXT = new Color(0x4A, 0x2C, 0x3A);       // main text (dark berry)
    static final Color MUTED = new Color(0xA0, 0x72, 0x8A);      // small / secondary text
    static final Color ACCENT = new Color(0xE7, 0x54, 0x80);     // buttons and rows bars (strong pink)
    static final Color MINT = new Color(0x4F, 0xD1, 0xA5);       // blocks bars (mint green)
    static final Color GOOD = new Color(0x5B, 0xBF, 0x9A);       // "correct" (green)
    static final Color BAD = new Color(0xE5, 0x53, 0x5F);        // "not correct" (red)

    private static final String ALL_SIZES = "All sizes";
    private static final int[] EVERY_SIZE = {128, 256, 512, 1024};

    // ---- controls (left side) ----
    private final JComboBox<String> sizeBox =
            new JComboBox<>(new String[]{"128", "256", "512", "1024", ALL_SIZES});
    private final JSpinner runsSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
    private final JSpinner threadsSpinner = new JSpinner(
            new SpinnerNumberModel(Runtime.getRuntime().availableProcessors(), 1, 128, 1));
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(32, 1, 4096, 1));
    private final RoundedButton runButton = new RoundedButton("Run benchmark");

    // ---- output (right side) ----
    private final StatCard bestSpeedupCard = new StatCard("Best speedup", ACCENT);
    private final StatCard bestAlgorithmCard = new StatCard("Fastest algorithm", MINT);
    private final StatCard correctnessCard = new StatCard("Results correct", GOOD);
    private final SpeedupChartPanel chartPanel = new SpeedupChartPanel();
    private final JTextArea outputArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Ready");

    public MatrixGUI() {
        super("Parallel Matrix Multiplication - Fork/Join");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout(0, 12));

        add(new HeaderPanel(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        sizeBox.setSelectedItem("256");
        runButton.addActionListener(e -> runBenchmark());

        setSize(1100, 760);
        setMinimumSize(new Dimension(900, 640));
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------
    // Layout
    // ---------------------------------------------------------------

    /** Settings on the left, results on the right. */
    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 16, 0, 16));

        body.add(buildSidebar(), BorderLayout.WEST);
        body.add(buildResultsArea(), BorderLayout.CENTER);
        return body;
    }

    /** Vertical list of all the controls. */
    private JComponent buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(CARD);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRID),
                new EmptyBorder(16, 16, 16, 16)));
        sidebar.setPreferredSize(new Dimension(210, 100));

        JLabel title = new JLabel("Settings");
        title.setFont(BASE.deriveFont(Font.BOLD, 16f));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(labelled("Matrix size", sizeBox));
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(labelled("Runs", runsSpinner));
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(labelled("Threads", threadsSpinner));
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(labelled("Threshold", thresholdSpinner));
        sidebar.add(Box.createVerticalStrut(20));

        runButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        runButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        sidebar.add(runButton);
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JComponent labelled(String text, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(text);
        label.setFont(BASE.deriveFont(12f));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));

        panel.add(label);
        panel.add(Box.createVerticalStrut(3));
        panel.add(field);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    /** Cards on top, chart in the middle, table at the bottom. */
    private JComponent buildResultsArea() {
        JPanel results = new JPanel(new BorderLayout(0, 12));
        results.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setOpaque(false);
        cards.add(bestSpeedupCard);
        cards.add(bestAlgorithmCard);
        cards.add(correctnessCard);

        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        outputArea.setBackground(CARD);
        outputArea.setForeground(TEXT);
        outputArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane tableScroll = new JScrollPane(outputArea);
        tableScroll.setBorder(BorderFactory.createLineBorder(GRID));
        tableScroll.setPreferredSize(new Dimension(100, 190));

        results.add(cards, BorderLayout.NORTH);
        results.add(chartPanel, BorderLayout.CENTER);
        results.add(tableScroll, BorderLayout.SOUTH);
        return results;
    }

    private JComponent buildStatusBar() {
        statusLabel.setFont(BASE.deriveFont(12f));
        statusLabel.setForeground(MUTED);
        statusLabel.setBorder(new EmptyBorder(0, 18, 10, 18));
        return statusLabel;
    }

    // ---------------------------------------------------------------
    // Running the benchmark
    // ---------------------------------------------------------------

    private void runBenchmark() {
        String selectedSize = (String) sizeBox.getSelectedItem();
        final boolean runEverything = ALL_SIZES.equals(selectedSize);
        final int[] sizes = runEverything ? EVERY_SIZE : new int[]{Integer.parseInt(selectedSize)};

        final int runs = (Integer) runsSpinner.getValue();
        final int threads = (Integer) threadsSpinner.getValue();
        final int threshold = (Integer) thresholdSpinner.getValue();

        runButton.setEnabled(false);
        statusLabel.setText(runEverything ? "Running all sizes ..." : "Running size " + selectedSize + " ...");
        outputArea.setText("");

        // SwingWorker keeps the window responsive during the long computation.
        SwingWorker<Result, Void> worker = new SwingWorker<>() {
            @Override
            protected Result doInBackground() {
                MatrixBenchmark benchmark = new MatrixBenchmark(runs, threads, threshold);
                benchmark.runAll(sizes);

                BenchmarkReporter reporter = benchmark.getReporter();
                return new Result(captureTable(reporter), reporter.getRows());
            }

            @Override
            protected void done() {
                try {
                    showResult(get());
                    statusLabel.setText("Finished");
                } catch (Exception ex) {
                    Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                    statusLabel.setText("Benchmark failed");
                    JOptionPane.showMessageDialog(MatrixGUI.this,
                            "The benchmark failed:\n" + cause.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    runButton.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    /** printTable() writes to System.out, so we redirect it for a moment to get the text. */
    private static String captureTable(BenchmarkReporter reporter) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true));
            reporter.printTable();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private void showResult(Result result) {
        outputArea.setText(result.tableText);
        outputArea.setCaretPosition(0);
        chartPanel.setRows(result.rows);

        BenchmarkReporter.Row bestSpeedup = null;
        BenchmarkReporter.Row fastest = null;
        boolean allCorrect = true;

        for (BenchmarkReporter.Row row : result.rows) {
            if (bestSpeedup == null || row.speedup() > bestSpeedup.speedup()) bestSpeedup = row;
            if (fastest == null || row.avgMs() < fastest.avgMs()) fastest = row;
            if (!row.correct()) allCorrect = false;
        }

        if (bestSpeedup != null) {
            bestSpeedupCard.set(String.format("%.2fx", bestSpeedup.speedup()),
                    bestSpeedup.algorithm() + " (size " + bestSpeedup.size() + ")");
            bestAlgorithmCard.set(fastest.algorithm(),
                    String.format("%.1f ms (size %d)", fastest.avgMs(), fastest.size()));
        }
        correctnessCard.set(allCorrect ? "Yes" : "No", "compared with sequential");
        correctnessCard.setAccent(allCorrect ? GOOD : BAD);
    }

    /** Picks the bar color from the algorithm name: blocks = mint, rows = pink, sequential = gray. */
    private static Color colorFor(String algorithm) {
        if (algorithm.contains("Block")) return MINT;
        if (algorithm.contains("ForkJoin")) return ACCENT;
        return MUTED;
    }

    // ---------------------------------------------------------------
    // Inner classes
    // ---------------------------------------------------------------

    /** Table text plus the raw rows, so the chart and cards can use the same data. */
    private static class Result {
        final String tableText;
        final List<BenchmarkReporter.Row> rows;

        Result(String tableText, List<BenchmarkReporter.Row> rows) {
            this.tableText = tableText;
            this.rows = rows;
        }
    }

    private static class HeaderPanel extends JPanel {
        HeaderPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 4, 18));

            JLabel title = new JLabel("Parallel Matrix Multiplication");
            title.setFont(BASE.deriveFont(Font.BOLD, 22f));
            title.setForeground(TEXT);

            JLabel subtitle = new JLabel("Sequential vs Fork/Join (rows and blocks)");
            subtitle.setFont(BASE.deriveFont(12f));
            subtitle.setForeground(MUTED);

            add(title);
            add(Box.createVerticalStrut(2));
            add(subtitle);
        }
    }

    private static class StatCard extends JPanel {
        private final JLabel valueLabel = new JLabel("-");
        private final JLabel subLabel = new JLabel(" ");
        private Color accent;

        StatCard(String title, Color accent) {
            this.accent = accent;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(12, 20, 12, 12));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(BASE.deriveFont(12f));
            titleLabel.setForeground(MUTED);

            valueLabel.setFont(BASE.deriveFont(Font.BOLD, 22f));
            valueLabel.setForeground(TEXT);

            subLabel.setFont(BASE.deriveFont(11f));
            subLabel.setForeground(MUTED);

            add(titleLabel);
            add(Box.createVerticalStrut(2));
            add(valueLabel);
            add(subLabel);
        }

        void set(String value, String subText) {
            valueLabel.setText(value);
            subLabel.setText(subText);
        }

        void setAccent(Color accent) {
            this.accent = accent;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float w = getWidth() - 1;
            float h = getHeight() - 1;

            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
            g2.setColor(GRID);
            g2.draw(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
            g2.setColor(accent);
            g2.fill(new RoundRectangle2D.Float(0, 10, 6, getHeight() - 20, 6, 6));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Grouped bar chart: one group per matrix size, one bar per algorithm, height = speedup. */
    private static class SpeedupChartPanel extends JPanel {
        private List<BenchmarkReporter.Row> rows = List.of();

        SpeedupChartPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 240));
        }

        void setRows(List<BenchmarkReporter.Row> rows) {
            this.rows = rows;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 14, 14));
            g2.setColor(GRID);
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 14, 14));

            if (rows.isEmpty()) {
                g2.setColor(MUTED);
                g2.setFont(BASE);
                g2.drawString("Run the benchmark to see the speedup chart", 24, h / 2);
                g2.dispose();
                return;
            }

            // Group the rows by matrix size, keeping the original order.
            Map<Integer, List<BenchmarkReporter.Row>> groups = new LinkedHashMap<>();
            double maxSpeedup = 1;
            for (BenchmarkReporter.Row row : rows) {
                groups.computeIfAbsent(row.size(), k -> new ArrayList<>()).add(row);
                maxSpeedup = Math.max(maxSpeedup, row.speedup());
            }

            int left = 24, right = 24, top = 44, bottom = 36;
            int chartW = w - left - right;
            int chartH = h - top - bottom;
            int groupSlot = chartW / groups.size();

            g2.setColor(GRID);
            g2.drawLine(left, top + chartH, left + chartW, top + chartH);

            int groupIndex = 0;
            for (Map.Entry<Integer, List<BenchmarkReporter.Row>> group : groups.entrySet()) {
                List<BenchmarkReporter.Row> groupRows = group.getValue();
                int gap = 6;
                int barW = Math.max(8, Math.min(48, (groupSlot - 24) / groupRows.size() - gap));
                int groupW = groupRows.size() * (barW + gap) - gap;
                int startX = left + groupIndex * groupSlot + (groupSlot - groupW) / 2;

                for (int i = 0; i < groupRows.size(); i++) {
                    BenchmarkReporter.Row row = groupRows.get(i);
                    int barH = (int) (chartH * (row.speedup() / maxSpeedup));
                    int x = startX + i * (barW + gap);
                    int y = top + chartH - barH;

                    g2.setColor(colorFor(row.algorithm()));
                    g2.fill(new RoundRectangle2D.Float(x, y, barW, barH, 8, 8));

                    g2.setColor(TEXT);
                    g2.setFont(BASE.deriveFont(Font.BOLD, 11f));
                    String value = String.format("%.2fx", row.speedup());
                    g2.drawString(value, x + (barW - g2.getFontMetrics().stringWidth(value)) / 2, y - 5);
                }

                g2.setColor(MUTED);
                g2.setFont(BASE.deriveFont(12f));
                String sizeText = "Size " + group.getKey();
                int labelX = left + groupIndex * groupSlot
                        + (groupSlot - g2.getFontMetrics().stringWidth(sizeText)) / 2;
                g2.drawString(sizeText, labelX, top + chartH + 20);
                groupIndex++;
            }

            drawLegend(g2, left);
            g2.dispose();
        }

        private void drawLegend(Graphics2D g2, int startX) {
            String[] names = {"Sequential", "Fork/Join rows", "Fork/Join blocks"};
            Color[] colors = {MUTED, ACCENT, MINT};

            g2.setFont(BASE.deriveFont(12f));
            int x = startX;
            for (int i = 0; i < names.length; i++) {
                g2.setColor(colors[i]);
                g2.fill(new RoundRectangle2D.Float(x, 16, 12, 12, 4, 4));
                g2.setColor(TEXT);
                g2.drawString(names[i], x + 18, 27);
                x += 18 + g2.getFontMetrics().stringWidth(names[i]) + 22;
            }
        }
    }

    /** Simple rounded button that matches the pink theme. */
    private static class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setFont(BASE.deriveFont(Font.BOLD, 13f));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 22, 10, 22));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = !isEnabled() ? GRID : getModel().isRollover() ? ACCENT.brighter() : ACCENT;
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MatrixGUI().setVisible(true));
    }
}