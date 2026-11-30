package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import java.util.ArrayList;
import java.util.List;

public class ExpenseRepository {
    private final List<Expense> expenses = new ArrayList<>();

    public void addExpense(Expense expense) {

        // Null validation
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }

        // Duplicate validation
        for (Expense existingExpense : expenses) {
            if (existingExpense.getExpenseId() == expense.getExpenseId()) {
                throw new IllegalArgumentException("Expense already exists");
            }
        }

        // Add expense
        expenses.add(expense);
    }
}