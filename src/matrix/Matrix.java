package matrix;

public class Matrix {
    private double[][] data;
    private int rows;
    private int cols;

    public Matrix(int rows, int cols) {

        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException(
                "Rows and columns must be positive"
            );
        }

        this.rows = rows;
        this.cols = cols;
        this.data = new double[rows][cols];
    }

    public Matrix(double[][] values) {

        if (values == null || values.length == 0) {
            throw new IllegalArgumentException(
                "Matrix cannot be null or empty"
            );
        }

        if (values[0] == null || values[0].length == 0) {
            throw new IllegalArgumentException(
                "Matrix rows cannot be empty"
            );
        }

        this.rows = values.length;
        this.cols = values[0].length;

        this.data = new double[rows][cols];

        for (int i = 0; i < rows; i++) {

            if (values[i] == null || values[i].length != cols) {
                throw new IllegalArgumentException(
                    "All rows must have the same length"
                );
            }

            for (int j = 0; j < cols; j++) {
                this.data[i][j] = values[i][j];
            }
        }
    }

    public int getRowCount() {
        return rows;
    }

    public int getColCount() {
        return cols;
    }

    public double get(int row, int col) {
        return data[row][col];
    }
    
    public void set(int row, int col, double value) {
        data[row][col] = value;
    }

    public double[] getRow(int row) {
        return data[row];
    }

    public boolean approxEquals(Matrix other, double eps) {

        if (other == null) {
            return false;
        }

        if (this.rows != other.rows ||
            this.cols != other.cols) {
            return false;
        }

        for (int i = 0; i < rows; i++) {

            for (int j = 0; j < cols; j++) {

                if (Math.abs(this.data[i][j] -
                             other.data[i][j]) > eps) {
                    return false;
                }
            }
        }

        return true;
    }
    @Override
    public String toString() {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < rows; i++) {

            result.append("[ ");

            for (int j = 0; j < cols; j++) {
                result.append(data[i][j]).append(" ");
            }

            result.append("]\n");
        }
        
        return result.toString();
    }
}
