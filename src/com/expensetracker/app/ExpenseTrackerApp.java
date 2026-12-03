package com.expensetracker.app;

import com.expensetracker.ui.ExpenseUI;

public class ExpenseTrackerApp {

    public static void main(String[] args) {

        try {
            ExpenseUI expenseUI = new ExpenseUI();
            expenseUI.showMenu();
        } catch (IllegalStateException e) {
            System.out.println("Application startup failed!");
            System.out.println("Error: " + e.getMessage());
            System.out.println("Please check your saved data files.");
        }
    }
}