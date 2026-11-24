# Parallel Matrix Multiplication (Fork/Join): Project 1

Skeleton repo: class names, method signatures and TODO comments are ready. Each person fills THEIR files only.

## Build and run (needs JDK 17+)
PowerShell (Windows):

    mkdir out
    javac -d out (Get-ChildItem src\matrix\*.java).FullName
    java -cp out matrix.MatrixBenchmark

Mac / Linux:

    mkdir out
    javac -d out src/matrix/*.java
    java -cp out matrix.MatrixBenchmark

## Who owns what (one owner per file = no merge conflicts)

| Pair | Person | Code files | Report section |
|------|--------|-----------|----------------|
| A | 1 | `Matrix.java`, `MatrixMultiplier.java`, `MatrixGenerator.java` | `docs/report_p1.md` (problem description + final report assembly) |
| A | 2 | `SequentialMatrixMultiplier.java`, `BenchmarkReporter.java` | `docs/report_p2.md` (OOP design) |
| B | 3 | `ForkJoinMatrixMultiplier.java` | `docs/report_p3.md` (row-range strategy + threshold) |
| B | 4 | `BlockForkJoinMatrixMultiplier.java` (bonus +2) | `docs/report_p4.md` (strategy comparison) |
| C | 5 | `MatrixBenchmark.java` | `docs/report_p5.md` (benchmark results) |
| C | 6 | `MatrixGUI.java` (bonus +3) | `docs/report_p6.md` (discussion + GUI) |

Pairs: A (1+2) = foundation, B (3+4) = Fork/Join, C (5+6) = measuring and GUI. People in a pair review each other's Pull Requests.

## Git Workflow (Pull & Push)

To avoid conflicts and ensure that all team members are working on the latest version, everyone must follow these steps.

### 1. Clone the Repository (First Time Only)

```bash
git clone https://github.com/sarrahmuhamed27/parallel-matrix-multiplication-fork-join-.git

cd parallel-matrix-multiplication-fork-join-
```

### 2. Pull the Latest Changes (Before Starting Your Work)

Always pull the latest changes before starting any task.

```bash
git pull origin main
```

### 3. Do Your Assigned Work

Work only on your assigned files to avoid interfering with other team members' work.

### 4. Commit Your Changes

After finishing your work, run:

```bash
git add .
git commit -m "Describe your changes"
```

### 5. Push Your Changes

Upload your changes to the remote repository:

```bash
git push origin main
```

### Important Notes

- Always pull before starting your work.
- Always commit before pushing.
- Make sure your changes are saved and tested before pushing.
- Avoid modifying files assigned to other team members.
- If your push is rejected, pull the latest changes, resolve any conflicts, and push again.
- Coordinate with your teammates if multiple members need to modify the same file.

**Team Workflow: Pull → Work → Commit → Push**
## What the assignment requires
Sequential + Fork/Join multiplication with a configurable threshold, a benchmark that prints average runtime and speedup on several sizes, OOP design, a 3-4 page report and a 5-8 minute presentation. Bonus: up to +3 GUI, up to +2 second decomposition strategy or threshold tuning.
