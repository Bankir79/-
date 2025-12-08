package com.matrixcalculator;
/**
 * Class for representing matrix and working with its data.
 * Encapsulates two-dimensional array and provides access methods.
 */
public class Matrix {
    private final double[][] data;
    private final int rows;
    private final int cols;

    /**
     * Matrix constructor from ready two-dimensional array.
     * @param data two-dimensional array of numerical data
     * @throws IllegalArgumentException if data is null or empty
     */
    public Matrix(double[][] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Matrix data cannot be null or empty");
        }
        this.rows = data.length;
        this.cols = data[0].length;
        this.data = data;
    }
    /**
     * Gets the number of rows in the matrix.
     * @return number of rows
     */
    public int getRows() { return rows; }
    /**
     * Gets the number of columns in the matrix.
     * @return number of columns
     */
    public int getCols() { return cols; }
    /**
     * Gets the underlying data array of the matrix.
     * @return two-dimensional array containing all matrix elements
     */
    public double[][] getData() { return data; }

    /**
     * Get matrix element by specified indices.
     * @param row row index (starts from 0)
     * @param col column index (starts from 0)
     * @return element value
     * @throws IndexOutOfBoundsException if indices are out of matrix bounds
     */
    public double get(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IndexOutOfBoundsException(
                    String.format("Indices [%d,%d] are out of matrix bounds %dx%d",
                            row, col, rows, cols));
        }
        return data[row][col];
    }

    /**
     * Convert matrix to string representation for output.
     * @return formatted string representation of matrix
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sb.append(String.format("%10.2f", data[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}