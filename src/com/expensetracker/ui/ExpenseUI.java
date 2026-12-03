package com.expensetracker.ui;

import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class ExpenseUI {

    private final Scanner scanner = new Scanner(System.in);

    private final ExpenseRepository repository =
            new ExpenseRepository();

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);


    // ==========================================
    // ADD EXPENSE
    // ==========================================

    public void addExpense() {

        System.out.println("========== ADD EXPENSE ==========");

        try {

            double amount = readValidAmount("Enter amount: ");

            String category = readValidCategory("Enter category: ");

            String description =
                    readValidDescription("Enter description: ");

            String date =
                    readValidDate("Enter date (dd-MM-yyyy): ");

            String paymentMode =
                    readValidPaymentMode("Enter payment mode (Cash/UPI): ");

            Expense expense = new Expense(
                    amount,
                    category,
                    description,
                    date,
                    paymentMode
            );

            repository.addExpense(expense);

            System.out.println(
                    "Expense added and saved successfully!"
            );

            System.out.println(
                    "Expense ID: " + expense.getExpenseId()
            );

        } catch (IOException e) {

            System.out.println(
                    "File saving error: " + e.getMessage()
            );

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }


    // ==========================================
    // VIEW ALL EXPENSES
    // ==========================================

    public void viewExpenses() {

        System.out.println("========== VIEW EXPENSES ==========");

        List<Expense> expenseList =
                repository.getAllExpenses();

        if (expenseList.isEmpty()) {

            System.out.println("No expenses found!");
            return;
        }

        for (Expense expense : expenseList) {

            System.out.println(expense);
        }
    }


    // ==========================================
    // SEARCH EXPENSE
    // ==========================================

    public void searchExpense() {

        System.out.println("========== SEARCH EXPENSE ==========");

        int expenseId = readValidId();

        Expense expense =
                repository.findExpenseById(expenseId);

        if (expense == null) {

            System.out.println("Expense not found!");

        } else {

            System.out.println("Expense found!");
            System.out.println(expense);
        }
    }


    // ==========================================
    // UPDATE EXPENSE
    // ==========================================

    public void updateExpense() {

        System.out.println("========== UPDATE EXPENSE ==========");

        try {

            int expenseId = readValidId();

            Expense expense =
                    repository.findExpenseById(expenseId);

            if (expense == null) {

                System.out.println("Expense not found!");
                return;
            }

            System.out.println("Current expense details:");
            System.out.println(expense);

            // Store original values for rollback

            double oldAmount = expense.getAmount();
            String oldCategory = expense.getCategory();
            String oldDescription = expense.getDescription();
            String oldDate = expense.getDate();
            String oldPaymentMode = expense.getPaymentMode();

            System.out.println("1. Update Amount");
            System.out.println("2. Update Category");
            System.out.println("3. Update Description");
            System.out.println("4. Update Date");
            System.out.println("5. Update Payment Mode");
            System.out.println("6. Cancel");

            int choice = readMenuChoice(
                    "Enter your choice: ", 1, 6
            );

            switch (choice) {

                case 1:

                    expense.setAmount(
                            readValidAmount("Enter new amount: ")
                    );
                    break;

                case 2:

                    expense.setCategory(
                            readValidCategory("Enter new category: ")
                    );
                    break;

                case 3:

                    expense.setDescription(
                            readValidDescription("Enter new description: ")
                    );
                    break;

                case 4:

                    expense.setDate(
                            readValidDate("Enter new date (dd-MM-yyyy): ")
                    );
                    break;

                case 5:

                    expense.setPaymentMode(
                            readValidPaymentMode(
                                    "Enter new payment mode (Cash/UPI): "
                            )
                    );
                    break;

                case 6:

                    System.out.println("Update cancelled.");
                    return;
            }

            // Save updated expense into CSV

            try {

                repository.saveExpenses();

            } catch (IOException | RuntimeException e) {

                // Rollback: Restore original values

                expense.setAmount(oldAmount);
                expense.setCategory(oldCategory);
                expense.setDescription(oldDescription);
                expense.setDate(oldDate);
                expense.setPaymentMode(oldPaymentMode);

                throw e;
            }

            System.out.println(
                    "Expense updated and saved successfully!"
            );

            System.out.println(expense);

        } catch (IOException e) {

            System.out.println(
                    "File saving error: " + e.getMessage()
            );

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }


    // ==========================================
    // DELETE EXPENSE
    // ==========================================

    public void deleteExpense() {

        System.out.println("========== DELETE EXPENSE ==========");

        try {

            int expenseId = readValidId();

            Expense expense =
                    repository.findExpenseById(expenseId);

            if (expense == null) {

                System.out.println("Expense not found!");
                return;
            }

            System.out.println(expense);

            String confirmation;

            while (true) {

                System.out.print(
                        "Are you sure you want to delete? (Yes/No): "
                );

                confirmation = scanner.nextLine().strip();

                if ("Yes".equalsIgnoreCase(confirmation)
                        || "No".equalsIgnoreCase(confirmation)) {

                    break;
                }

                System.out.println(
                        "Error: Please enter Yes or No."
                );
            }

            if ("Yes".equalsIgnoreCase(confirmation)) {

                boolean deleted =
                        repository.deleteExpenseById(expenseId);

                if (deleted) {

                    System.out.println(
                            "Expense deleted and saved successfully!"
                    );

                } else {

                    System.out.println("Unable to delete expense.");
                }

            } else {

                System.out.println("Deletion cancelled.");
            }

        } catch (IOException e) {

            System.out.println(
                    "File saving error: " + e.getMessage()
            );

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }


    // ==========================================
    // AMOUNT INPUT VALIDATION
    // ==========================================

    private double readValidAmount(String message) {

        while (true) {

            System.out.print(message);

            try {

                double amount = Double.parseDouble(
                        scanner.nextLine().strip()
                );

                if (amount <= 0 || !Double.isFinite(amount)) {

                    System.out.println(
                            "Error: Amount must be a positive and finite number."
                    );

                } else {

                    return amount;
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Error: Enter a valid numeric amount."
                );
            }
        }
    }


    // ==========================================
    // CATEGORY INPUT VALIDATION
    // ==========================================

    private String readValidCategory(String message) {

        while (true) {

            System.out.print(message);

            String category = scanner.nextLine().strip();

            if (category.isBlank()) {

                System.out.println(
                        "Error: Category cannot be empty."
                );

            } else if (!category.matches("[a-zA-Z ]+")) {

                System.out.println(
                        "Error: Category must contain only letters and spaces."
                );

            } else {

                return category;
            }
        }
    }


    // ==========================================
    // DESCRIPTION INPUT VALIDATION
    // ==========================================

    private String readValidDescription(String message) {

        while (true) {

            System.out.print(message);

            String description = scanner.nextLine().strip();

            if (description.isBlank()) {

                System.out.println(
                        "Error: Description cannot be empty."
                );

            } else if (!description.matches(".*[a-zA-Z].*")) {

                System.out.println(
                        "Error: Description must contain at least one letter."
                );

            } else {

                return description;
            }
        }
    }


    // ==========================================
    // DATE INPUT VALIDATION
    // ==========================================

    private String readValidDate(String message) {

        while (true) {

            System.out.print(message);

            String date = scanner.nextLine().strip();

            if (date.isBlank()) {

                System.out.println(
                        "Error: Date cannot be empty."
                );

                continue;
            }

            try {

                LocalDate.parse(date, DATE_FORMATTER);

                return date;

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Error: Enter a valid date in dd-MM-yyyy format."
                );
            }
        }
    }


    // ==========================================
    // PAYMENT MODE INPUT VALIDATION
    // ==========================================

    private String readValidPaymentMode(String message) {

        while (true) {

            System.out.print(message);

            String paymentMode = scanner.nextLine().strip();

            if ("Cash".equalsIgnoreCase(paymentMode)) {

                return "Cash";

            } else if ("UPI".equalsIgnoreCase(paymentMode)) {

                return "UPI";

            } else {

                System.out.println(
                        "Error: Payment mode must be Cash or UPI."
                );
            }
        }
    }


    // ==========================================
    // EXPENSE ID INPUT VALIDATION
    // ==========================================

    private int readValidId() {

        while (true) {

            System.out.print("Enter expense ID: ");

            try {

                int expenseId = Integer.parseInt(
                        scanner.nextLine().strip()
                );

                if (expenseId <= 0) {

                    System.out.println(
                            "Error: Expense ID must be positive."
                    );

                } else {

                    return expenseId;
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Error: Enter a valid integer ID."
                );
            }
        }
    }


    // ==========================================
    // MENU CHOICE INPUT VALIDATION
    // ==========================================

    private int readMenuChoice(
            String message, int min, int max) {

        while (true) {

            System.out.print(message);

            try {

                int choice = Integer.parseInt(
                        scanner.nextLine().strip()
                );

                if (choice < min || choice > max) {

                    System.out.println(
                            "Error: Enter a choice between "
                                    + min + " and " + max + "."
                    );

                } else {

                    return choice;
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Error: Please enter a valid number."
                );
            }
        }
    }


    // ==========================================
    // MAIN MENU
    // ==========================================

    public void showMenu() {

        while (true) {

            System.out.println(
                    "\n========== SMART EXPENSE TRACKER =========="
            );

            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Search Expense by ID");
            System.out.println("4. Update Expense");
            System.out.println("5. Delete Expense");
            System.out.println("6. Exit");

            System.out.println(
                    "==========================================="
            );

            int choice = readMenuChoice(
                    "Enter your choice: ", 1, 6
            );

            switch (choice) {

                case 1:

                    addExpense();
                    break;

                case 2:

                    viewExpenses();
                    break;

                case 3:

                    searchExpense();
                    break;

                case 4:

                    updateExpense();
                    break;

                case 5:

                    deleteExpense();
                    break;

                case 6:

                    System.out.println(
                            "Thank you for using Smart Expense Tracker!"
                    );

                    scanner.close();
                    return;
            }
        }
    }
}
