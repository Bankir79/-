package com.matrixcalculator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.stream.IntStream;

/**
 * Service class for performing matrix operations.
 * All methods are static and don't require class instance creation.
 */
public class MatrixOperationsService {
    private static final Logger logger = LogManager.getLogger(MatrixOperationsService.class);

    /**
     * Adds two matrices.
     * @param a first matrix
     * @param b second matrix
     * @return result of matrix addition
     * @throws IllegalArgumentException if matrices have different dimensions
     */
    public static Matrix add(Matrix a, Matrix b) {
        logger.info("Executing matrix addition");
        logger.debug("Matrix A: {}x{}, Matrix B: {}x{}",
                a.getRows(), a.getCols(), b.getRows(), b.getCols());

        validateSameDimensions(a, b, "addition");

        double[][] result = new double[a.getRows()][a.getCols()];
        for (int i = 0; i < a.getRows(); i++) {
            for (int j = 0; j < a.getCols(); j++) {
                result[i][j] = a.get(i, j) + b.get(i, j);
            }
        }

        logger.debug("Matrix addition completed successfully");
        logger.trace("Result matrix: {}x{}", result.length, result[0].length);
        return new Matrix(result);
    }

    /**
     * Subtracts second matrix from first matrix.
     * @param a minuend matrix
     * @param b subtrahend matrix
     * @return result of matrix subtraction
     * @throws IllegalArgumentException if matrices have different dimensions
     */
    public static Matrix subtract(Matrix a, Matrix b) {
        logger.info("Executing matrix subtraction");
        logger.debug("Matrix A: {}x{}, Matrix B: {}x{}",
                a.getRows(), a.getCols(), b.getRows(), b.getCols());

        validateSameDimensions(a, b, "subtraction");

        double[][] result = new double[a.getRows()][a.getCols()];
        for (int i = 0; i < a.getRows(); i++) {
            for (int j = 0; j < a.getCols(); j++) {
                result[i][j] = a.get(i, j) - b.get(i, j);
            }
        }

        logger.debug("Matrix subtraction completed successfully");
        return new Matrix(result);
    }

    /**
     * Multiplies two matrices.
     * @param a first matrix
     * @param b second matrix
     * @return result of matrix multiplication
     * @throws IllegalArgumentException if matrices have incompatible dimensions
     */
    public static Matrix multiply(Matrix a, Matrix b) {
        logger.info("Executing matrix multiplication");
        logger.debug("Matrix A: {}x{}, Matrix B: {}x{}",
                a.getRows(), a.getCols(), b.getRows(), b.getCols());

        if (a.getCols() != b.getRows()) {
            String errorMsg = String.format(
                    "Incompatible sizes for multiplication: %dx%d and %dx%d",
                    a.getRows(), a.getCols(), b.getRows(), b.getCols());
            logger.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }

        double[][] result = new double[a.getRows()][b.getCols()];
        for (int i = 0; i < a.getRows(); i++) {
            for (int j = 0; j < b.getCols(); j++) {
                double sum = 0;
                for (int k = 0; k < a.getCols(); k++) {
                    sum += a.get(i, k) * b.get(k, j);
                }
                result[i][j] = sum;
            }
        }

        logger.debug("Matrix multiplication completed successfully");
        logger.trace("Result matrix: {}x{}", result.length, result[0].length);
        return new Matrix(result);
    }

    /**
     * Calculates determinant of a square matrix.
     * @param matrix input matrix
     * @return determinant value
     * @throws IllegalArgumentException if matrix is not square
     */
    public static double determinant(Matrix matrix) {
        logger.info("Calculating matrix determinant");
        logger.debug("Matrix size: {}x{}", matrix.getRows(), matrix.getCols());

        if (matrix.getRows() != matrix.getCols()) {
            logger.error("Matrix must be square for determinant calculation. Size: {}x{}",
                    matrix.getRows(), matrix.getCols());
            throw new IllegalArgumentException("Matrix must be square for determinant calculation");
        }

        double det = calculateDeterminant(matrix.getData());
        logger.info("Matrix determinant calculated: {}", det);
        return det;
    }

    private static double calculateDeterminant(double[][] matrix) {
        int n = matrix.length;
        logger.trace("Calculating determinant for {}x{} matrix", n, n);

        // Recursion base cases
        if (n == 1) {
            logger.trace("Base case 1x1: determinant = {}", matrix[0][0]);
            return matrix[0][0];
        }
        if (n == 2) {
            double det = matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0];
            logger.trace("Base case 2x2: determinant = {}", det);
            return det;
        }

        double det = 0;
        for (int i = 0; i < n; i++) {
            double[][] minor = getMinor(matrix, 0, i);
            double minorDet = calculateDeterminant(minor);
            double term = Math.pow(-1, i) * matrix[0][i] * minorDet;
            det += term;
            logger.trace("Term {}: {} * {} * {} = {}", i, Math.pow(-1, i), matrix[0][i], minorDet, term);
        }

        logger.trace("Final determinant: {}", det);
        return det;
    }

    private static double[][] getMinor(double[][] matrix, int excludedRow, int excludedCol) {
        int n = matrix.length;
        double[][] minor = new double[n - 1][n - 1];

        int rowIndex = 0;
        for (int i = 0; i < n; i++) {
            if (i == excludedRow) continue;

            int colIndex = 0;
            for (int j = 0; j < n; j++) {
                if (j == excludedCol) continue;
                minor[rowIndex][colIndex++] = matrix[i][j];
            }
            rowIndex++;
        }

        logger.trace("Minor for ({}, {}): {}x{} matrix", excludedRow, excludedCol, minor.length, minor[0].length);
        return minor;
    }

    private static void validateSameDimensions(Matrix a, Matrix b, String operation) {
        if (a.getRows() != b.getRows() || a.getCols() != b.getCols()) {
            String errorMsg = String.format(
                    "Incompatible sizes for %s: %dx%d and %dx%d",
                    operation, a.getRows(), a.getCols(), b.getRows(), b.getCols());
            logger.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        logger.debug("Matrices have compatible dimensions for {}: {}x{}",
                operation, a.getRows(), a.getCols());
    }
}