package com.matrixcalculator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;

/**
 * Main application class for matrix operations.
 * Provides command-line interface for reading matrices from files
 * and performing mathematical operations on them.
 */
public class MatrixCalculator {
    private static final Logger logger = LogManager.getLogger(MatrixCalculator.class);

    /**
     * Entry point of the application.
     * Accepts two command line arguments - paths to matrix files.
     * @param args command line arguments: [file1] [file2]
     */
    public static void main(String[] args) {
        logger.info("Starting matrix calculator application");
        logger.debug("Command line arguments: {}", (Object) args);

        if (args.length != 2) {
            logger.error("Wrong number of command line arguments: {}", args.length);
            logger.info("Usage: java -jar MatrixCalculator.jar <file1> <file2>");
            logger.info("Example: java -jar MatrixCalculator.jar matrix1.txt matrix2.txt");
            return;
        }

        try {
            executeMatrixOperations(args[0], args[1]);
            logger.info("Application finished successfully");
        } catch (Exception e) {
            logger.error("Critical error during application execution: {}", e.getMessage(), e);
        }
    }

    private static void executeMatrixOperations(String filePath1, String filePath2) {
        logger.info("Executing matrix operations with files: {} and {}", filePath1, filePath2);

        try {
            Matrix matrixA = FileMatrixReader.readMatrix(filePath1);
            Matrix matrixB = FileMatrixReader.readMatrix(filePath2);

            logger.info("Matrices loaded successfully: A={}x{}, B={}x{}",
                    matrixA.getRows(), matrixA.getCols(),
                    matrixB.getRows(), matrixB.getCols());

            displayMatrixInfo(matrixA, matrixB);
            performAllOperations(matrixA, matrixB);

        } catch (IOException e) {
            logger.error("File reading error for files {} or {}: {}", filePath1, filePath2, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            logger.warn("Data format error: {}", e.getMessage());
        }
    }

    private static void displayMatrixInfo(Matrix a, Matrix b) {
        logger.debug("Displaying matrix information");
        StringBuilder info = new StringBuilder();
        info.append("=".repeat(50)).append("\n");
        info.append("MATRIX INFORMATION:\n");
        info.append(String.format("Matrix A: %d x %d%n", a.getRows(), a.getCols()));
        info.append(String.format("Matrix B: %d x %d%n", b.getRows(), b.getCols()));
        info.append("=".repeat(50)).append("\n");
        logger.info("\n{}", info.toString());
    }

    private static void performAllOperations(Matrix a, Matrix b) {
        logger.info("Performing all matrix operations");
        logger.info("\nCALCULATION RESULTS:");

        performOperation("ADDITION", () -> MatrixOperationsService.add(a, b));
        performOperation("SUBTRACTION (A - B)", () -> MatrixOperationsService.subtract(a, b));
        performOperation("MULTIPLICATION", () -> MatrixOperationsService.multiply(a, b));
        performDeterminantOperation("DETERMINANT OF MATRIX A", a);
        performDeterminantOperation("DETERMINANT OF MATRIX B", b);
    }

    private static void performOperation(String operationName, MatrixOperation operation) {
        logger.debug("Performing operation: {}", operationName);
        logger.info("\n{}:", operationName);
        try {
            Matrix result = operation.execute();
            logger.info("{}", result.toString());
            logger.info("Operation '{}' completed successfully", operationName);
        } catch (IllegalArgumentException e) {
            logger.warn("Cannot perform operation '{}': {}", operationName, e.getMessage());
        }
    }

    private static void performDeterminantOperation(String operationName, Matrix matrix) {
        logger.debug("Calculating determinant: {}", operationName);
        logger.info("\n{}:", operationName);
        try {
            double determinant = MatrixOperationsService.determinant(matrix);
            logger.info("Result: {:.2f}", determinant);
            logger.info("{} calculated successfully: {}", operationName, determinant);
        } catch (IllegalArgumentException e) {
            logger.warn("Cannot calculate {}: {}", operationName, e.getMessage());
        }
    }

    @FunctionalInterface
    private interface MatrixOperation {
        Matrix execute();
    }
}