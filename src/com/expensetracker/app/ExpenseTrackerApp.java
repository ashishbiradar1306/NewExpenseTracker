package com.expensetracker.app;

import com.expensetracker.ui.ExpenseUI;

public class ExpenseTrackerApp {

    public static void main(String[] args) {

        try {
            ExpenseUI expenseUI = new ExpenseUI();
            expenseUI.showMenu();
        } catch (IllegalStateException e) {
            System.err.println("Application startup failed!");
            System.err.println("Error: " + e.getMessage());
            System.err.println("Please check your saved data files.");
        }
    }
}