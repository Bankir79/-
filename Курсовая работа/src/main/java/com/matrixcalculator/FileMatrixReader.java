package com.matrixcalculator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.*;
import java.util.*;

/**
 * Class for reading matrices from text files.
 * Processes various delimiter formats and checks data integrity.
 */
public class FileMatrixReader {
    private static final Logger logger = LogManager.getLogger(FileMatrixReader.class);

    /**
     * Reads matrix from specified file.
     * @param filePath path to matrix file
     * @return Matrix object with data from file
     * @throws IOException if file reading error occurred
     * @throws IllegalArgumentException if data format is incorrect
     */
    public static Matrix readMatrix(String filePath) throws IOException {
        logger.info("Reading matrix from file: {}", filePath);
        logger.debug("File path: {}", filePath);

        List<double[]> rowsList = new ArrayList<>();
        int expectedCols = -1;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    logger.trace("Skipping empty line {}", lineNumber);
                    continue;
                }

                String[] tokens = line.split("\\s+");
                logger.trace("Line {}: {} tokens", lineNumber, tokens.length);

                double[] row = parseLineToDoubleArray(tokens, lineNumber, filePath);

                if (expectedCols == -1) {
                    expectedCols = row.length;
                    logger.debug("Setting expected columns: {}", expectedCols);
                } else if (row.length != expectedCols) {
                    logger.error("Inconsistent columns in line {}: expected {}, got {}",
                            lineNumber, expectedCols, row.length);
                    throw new IllegalArgumentException(
                            String.format("Inconsistent number of columns in line %d. Expected: %d, got: %d",
                                    lineNumber, expectedCols, row.length));
                }

                rowsList.add(row);
            }
        } catch (IOException e) {
            logger.error("IO error while reading file {}: {}", filePath, e.getMessage(), e);
            throw e;
        }

        if (rowsList.isEmpty()) {
            logger.error("File contains no valid matrix data: {}", filePath);
            throw new IllegalArgumentException("File contains no valid matrix data: " + filePath);
        }

        double[][] matrixData = rowsList.toArray(new double[0][]);
        logger.info("Successfully read matrix {}x{} from {}",
                matrixData.length, matrixData[0].length, filePath);

        return new Matrix(matrixData);
    }

    private static double[] parseLineToDoubleArray(String[] tokens, int lineNumber, String filePath) {
        logger.trace("Parsing line {} with {} tokens", lineNumber, tokens.length);
        double[] row = new double[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            try {
                row[i] = Double.parseDouble(tokens[i]);
                logger.trace("Token {}: '{}' -> {}", i, tokens[i], row[i]);
            } catch (NumberFormatException e) {
                logger.error("Invalid number format in file {} at line {}, column {}: '{}'",
                        filePath, lineNumber, i + 1, tokens[i]);
                throw new IllegalArgumentException(
                        String.format("Invalid number format in line %d, column %d: '%s'",
                                lineNumber, i + 1, tokens[i]));
            }
        }
        return row;
    }
}