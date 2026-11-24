package matrix;

/**
 * Common contract for every multiplication strategy.
 * OWNER: Person 1
 * This file is the agreed contract: do NOT change signatures without telling the whole team.
 */
public interface MatrixMultiplier {

    /** Returns A x B. Throws IllegalArgumentException if the dimensions do not match. */
    Matrix multiply(Matrix a, Matrix b);

    /** Short name used in benchmark tables, e.g. "Sequential". */
    String getName();
}
