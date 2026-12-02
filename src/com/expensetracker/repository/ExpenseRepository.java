package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import com.expensetracker.util.ExpenseFileHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseRepository {

    private final List<Expense> expenses;

    // Constructor: Load saved expenses automatically

    public ExpenseRepository() {

        try {

            expenses = ExpenseFileHandler.loadExpenses();

            System.out.println(
                    "Saved expenses loaded successfully!"
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to load saved expenses: "
                            + e.getMessage(), e
            );
        }
    }

    // Add Expense

    public void addExpense(Expense expense)
            throws IOException {

        if (expense == null) {
            throw new IllegalArgumentException(
                    "Expense cannot be null"
            );
        }

        for (Expense existingExpense : expenses) {

            if (existingExpense.getExpenseId()
                    == expense.getExpenseId()) {

                throw new IllegalArgumentException(
                        "Expense already exists"
                );
            }
        }

        expenses.add(expense);

        try {

            saveExpenses();

        } catch (IOException | RuntimeException e) {

            expenses.remove(expense);
            throw e;
        }
    }

    // View All Expenses

    public List<Expense> getAllExpenses() {

        return new ArrayList<>(expenses);
    }

    // Search Expense by ID

    public Expense findExpenseById(int expenseId) {

        for (Expense expense : expenses) {

            if (expense.getExpenseId() == expenseId) {
                return expense;
            }
        }

        return null;
    }

    // Delete Expense

    public boolean deleteExpenseById(int expenseId)
            throws IOException {

        Expense expense = findExpenseById(expenseId);

        if (expense == null) {
            return false;
        }

        int index = expenses.indexOf(expense);

        expenses.remove(index);

        try {

            saveExpenses();

            return true;

        } catch (IOException | RuntimeException e) {

            expenses.add(index, expense);
            throw e;
        }
    }

    // Save all expenses permanently

    public void saveExpenses() throws IOException {

        ExpenseFileHandler.saveExpenses(expenses);
    }
}