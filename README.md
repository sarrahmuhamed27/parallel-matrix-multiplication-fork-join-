# Parallel Matrix Multiplication (Fork/Join) - Project 1

CS471 Parallel Processing (Fall 2026) - Team 4

This project implements matrix multiplication in Java using a sequential baseline and two Fork/Join parallel versions (row-range and 2D block). It includes a CLI benchmark with sanity checks, a randomized stress test, and a Swing GUI to run experiments and view speedup results.

## Requirements

- JDK 17 or higher (tested on Java 21; the code uses Java `record` classes).
- No external libraries are needed (uses standard Java, `java.util.concurrent`, and Swing).

## Build and run

Open a terminal in the project folder and compile the source files into `out`:

PowerShell (Windows):
```powershell
mkdir -Force out
javac -d out (Get-ChildItem src\matrix\*.java).FullName
```

CMD (Windows):
```cmd
if not exist out mkdir out
javac -d out src\matrix\*.java
```

Mac / Linux:
```bash
mkdir -p out
javac -d out src/matrix/*.java
```

### Run CLI benchmark and sanity checks
```bash
java -cp out matrix.MatrixBenchmark
```
By default this runs sizes `256, 512, 1024` with `10` runs, all available CPU threads, and `threshold = 32`. It prints the comparison table, saves the output to `results.csv`, and runs 5 sanity checks at the end.

You can pass custom arguments as `[sizes] [runs] [threads] [threshold]`:
```bash
java -cp out matrix.MatrixBenchmark 256,512,1024 10 16 64
```

### Run the GUI (Bonus)
```bash
java -cp out matrix.MatrixGUI
```
Lets you pick a matrix size (`128`, `256`, `512`, `1024`, or `All sizes`), number of runs, threads, and threshold, then plots the speedup bars and shows the results table.

### Run the stress test
```bash
java -cp out matrix.StressTest
```
Tests all three multipliers against a simple textbook `i-j-k` reference across 4,000 random matrices/configs, 600 repeated runs to check for race conditions, and invalid-input cases.

## Project files

- `src/matrix/Matrix.java` - matrix data storage, `identity()`, and `approxEquals()`
- `src/matrix/MatrixMultiplier.java` - common `AutoCloseable` interface for all multipliers
- `src/matrix/MatrixGenerator.java` - seeded random matrix generator
- `src/matrix/SequentialMatrixMultiplier.java` - sequential `i-k-j` baseline and dimension validation
- `src/matrix/ForkJoinMatrixMultiplier.java` - Fork/Join row-range decomposition
- `src/matrix/BlockForkJoinMatrixMultiplier.java` - Fork/Join 2D block decomposition (bonus)
- `src/matrix/MatrixBenchmark.java` - CLI benchmark runner, warm-up, timing, and sanity checks
- `src/matrix/BenchmarkReporter.java` - console table formatting and `results.csv` export
- `src/matrix/MatrixGUI.java` - Java Swing dashboard with speedup bar chart (bonus)
- `src/matrix/StressTest.java` - independent randomized and concurrency test suite
- `docs/Parallel Matrix Multiplication (Fork Join) – Report.pdf` - final project report
- `results.csv` - latest exported benchmark results

## Bonus features

- Swing GUI (`MatrixGUI`) that runs benchmarks in the background using `SwingWorker`, updates summary cards, draws a grouped speedup bar chart, and prints the full table.
- Second parallel decomposition strategy (`BlockForkJoinMatrixMultiplier`) using 2D tiles/blocks, compared directly against row-range splitting across multiple sizes and thresholds.

## Team

| Member | Contribution |
|--------|--------------|
| Samy Ahmed | `Matrix`, `MatrixMultiplier`, `MatrixGenerator`, report assembly and Fork/Join review |
| Badr Ragab | `SequentialMatrixMultiplier`, `BenchmarkReporter`, Fork/Join review |
| Dina Ahmed | `ForkJoinMatrixMultiplier` and threshold experiments |
| Mariam Kamal | `BlockForkJoinMatrixMultiplier` (bonus) and rows vs blocks comparison |
| Mariam Mohamed | `MatrixBenchmark` and benchmark experiments |
| Sara Mohamed | `MatrixGUI` (bonus), results discussion and live demo |