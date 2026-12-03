package com.expensetracker.util;

import com.expensetracker.model.Expense;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseFileHandler {

    private static final Path DATA_DIRECTORY =
            Path.of("data");

    private static final Path EXPENSE_FILE =
            DATA_DIRECTORY.resolve("expenses.csv");

    private static final Path ID_FILE =
            DATA_DIRECTORY.resolve("expense-id.txt");

    private static final String CSV_HEADER =
            "expenseId,amount,category,description,date,paymentMode";

    // Create data directory if it does not exist

    private static void createDataDirectory()
            throws IOException {

        Files.createDirectories(DATA_DIRECTORY);
    }

    // Save all expenses into CSV file

    public static void saveExpenses(List<Expense> expenses)
            throws IOException {

        createDataDirectory();

        Path tempFile = Files.createTempFile(
                DATA_DIRECTORY, "expenses-", ".tmp"
        );

        try {

            try (BufferedWriter writer =
                         Files.newBufferedWriter(tempFile)) {

                writer.write(CSV_HEADER);
                writer.newLine();

                for (Expense expense : expenses) {

                    String row =
                            expense.getExpenseId() + "," +
                                    expense.getAmount() + "," +
                                    escapeCSV(expense.getCategory()) + "," +
                                    escapeCSV(expense.getDescription()) + "," +
                                    escapeCSV(expense.getDate()) + "," +
                                    escapeCSV(expense.getPaymentMode());

                    writer.write(row);
                    writer.newLine();
                }
            }

            // Save ID counter before replacing expense file

            saveLastId();

            replaceFile(tempFile, EXPENSE_FILE);

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // Load all expenses from CSV file

    public static List<Expense> loadExpenses()
            throws IOException {

        List<Expense> expenses = new ArrayList<>();

        loadLastId();

        if (Files.notExists(EXPENSE_FILE)) {
            return expenses;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(EXPENSE_FILE)) {

            String header = reader.readLine();

            if (!CSV_HEADER.equals(header)) {
                throw new IOException("Invalid CSV file header");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                try {

                    List<String> values = parseCSV(line);

                    if (values.size() != 6) {
                        throw new IllegalArgumentException(
                                "Invalid number of columns"
                        );
                    }

                    int expenseId =
                            Integer.parseInt(values.get(0));

                    double amount =
                            Double.parseDouble(values.get(1));

                    String category = values.get(2);
                    String description = values.get(3);
                    String date = values.get(4);
                    String paymentMode = values.get(5);

                    // Check for duplicate IDs

                    for (Expense existing : expenses) {

                        if (existing.getExpenseId() == expenseId) {

                            throw new IllegalArgumentException(
                                    "Duplicate expense ID"
                            );
                        }
                    }

                    Expense expense = new Expense(
                            expenseId,
                            amount,
                            category,
                            description,
                            date,
                            paymentMode
                    );

                    expenses.add(expense);

                } catch (Exception e) {

                    throw new IOException(
                            "Invalid expense data at line "
                                    + lineNumber,
                            e
                    );
                }
            }
        }

        return expenses;
    }

    // Save last generated expense ID

    public static void saveLastId()
            throws IOException {

        createDataDirectory();

        Path tempFile = Files.createTempFile(
                DATA_DIRECTORY, "expense-id-", ".tmp"
        );

        try {

            Files.writeString(
                    tempFile,
                    String.valueOf(Expense.getIdCounter())
            );

            replaceFile(tempFile, ID_FILE);

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // Load last generated expense ID

    public static void loadLastId()
            throws IOException {

        if (Files.notExists(ID_FILE)) {
            return;
        }

        try {

            String content = Files.readString(ID_FILE).strip();

            int lastId = Integer.parseInt(content);

            Expense.restoreIdCounter(lastId);

        } catch (IllegalArgumentException e) {

            throw new IOException(
                    "Invalid expense ID counter file", e
            );
        }
    }

    // Escape commas and quotation marks in CSV values

    private static String escapeCSV(String value) {

        if (value.contains("\n") || value.contains("\r")) {

            throw new IllegalArgumentException(
                    "CSV values cannot contain line breaks"
            );
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Convert a CSV row into individual values

    private static List<String> parseCSV(String line) {

        List<String> values = new ArrayList<>();

        StringBuilder current = new StringBuilder();

        boolean insideQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (insideQuotes) {

                if (ch == '"') {

                    if (i + 1 < line.length()
                            && line.charAt(i + 1) == '"') {

                        current.append('"');
                        i++;

                    } else {

                        insideQuotes = false;
                        quoteClosed = true;
                    }

                } else {

                    current.append(ch);
                }

            } else if (ch == ',') {

                values.add(current.toString());
                current.setLength(0);
                quoteClosed = false;

            } else if (ch == '"'
                    && current.length() == 0
                    && !quoteClosed) {

                insideQuotes = true;

            } else {

                if (quoteClosed || ch == '"') {

                    throw new IllegalArgumentException(
                            "Invalid CSV formatting"
                    );
                }

                current.append(ch);
            }
        }

        if (insideQuotes) {

            throw new IllegalArgumentException(
                    "Unclosed quotation mark in CSV"
            );
        }

        values.add(current.toString());

        return values;
    }

    // Safely replace the existing file

    private static void replaceFile(Path source, Path target)
            throws IOException {

        try {

            Files.move(
                    source,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } catch (AtomicMoveNotSupportedException e) {

            Files.move(
                    source,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}

