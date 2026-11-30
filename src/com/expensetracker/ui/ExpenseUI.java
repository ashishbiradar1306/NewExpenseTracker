package com.expensetracker.ui;

import java.util.Scanner;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;

public class ExpenseUI {

    private final Scanner scanner = new Scanner(System.in);
    private final ExpenseRepository repository = new ExpenseRepository();

    public void addExpense() {

        System.out.println("========== ADD EXPENSE ==========");

        try {
            System.out.print("Enter amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();

            System.out.print("Enter category: ");
            String category = scanner.nextLine();

            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            System.out.print("Enter date (dd-MM-yyyy): ");
            String date = scanner.nextLine();

            System.out.print("Enter payment mode (Cash/UPI): ");
            String paymentMode = scanner.nextLine();

            // Create Expense object
            Expense expense = new Expense(
                    amount, category, description, date, paymentMode
            );

            // Store Expense object
            repository.addExpense(expense);

            System.out.println("Expense added successfully!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}