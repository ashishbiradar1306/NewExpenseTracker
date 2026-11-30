package com.expensetracker.test;

import com.expensetracker.model.Expense;

public class ExpenseTest {
    public static void main(String[] args) {

        Expense expense1 = null;
        Expense expense2 = null;
        Expense expense3 = null;

        try {
            expense1 = new Expense(
                    500, "Food", "Lunch", "30-11-2026", "UPI");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        if (expense1 != null) {
            System.out.println(expense1);
        }

        try {
            expense2 = new Expense(
                    200, "Travel", "Bus Ticket", "30-11-2026", "Cash");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }



        if (expense2 != null) {
            System.out.println(expense2);
        }

        try {
            expense3 = new Expense(
                    1500, "Shopping", "Cloths", "30-11-2026", "UPI");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        if (expense3 != null) {
            System.out.println(expense3);
        }

    }
}