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

## Git rules
1. Clone the repo, then create your own branch: `git checkout -b feature/p3-forkjoin` (use your person number).
2. Edit ONLY your own files. Do not change method signatures without telling the team (other people code against them).
3. Commit small and often. Push your branch and open a Pull Request into `main`.
4. Your pair partner reviews it, then merges. Always `git pull` main before starting a new piece of work.
5. Never commit `out/` or `results.csv` (already in `.gitignore`).

## Suggested order
- Week 1: Person 1 finishes `Matrix` + `MatrixGenerator` first (everyone depends on them). Person 2 does Sequential. Others code against the interface.
- Week 2: Fork/Join (3, 4), benchmark (5), reporter (2), GUI (6), then code review between pairs.
- Week 3: experiments (threshold, rows vs blocks, 256/512/1024), report, presentation.

## What the assignment requires
Sequential + Fork/Join multiplication with a configurable threshold, a benchmark that prints average runtime and speedup on several sizes, OOP design, a 3-4 page report and a 5-8 minute presentation. Bonus: up to +3 GUI, up to +2 second decomposition strategy or threshold tuning.
