package com.expensetracker.model;

import com.expensetracker.exception.InvalidAmountException;
import com.expensetracker.exception.InvalidCategoryException;
import com.expensetracker.exception.InvalidDescriptionException;
import com.expensetracker.exception.InvalidDateException;
import com.expensetracker.exception.InvalidPaymentModeException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Expense {

    // Instance and static variables

    private static int idCounter = 0;

    private final int expenseId;
    private double amount;
    private String category;
    private String description;
    private String date;
    private String paymentMode;

    // Constructor 1: Create a new expense

    public Expense(double amount, String category,
                   String description, String date,
                   String paymentMode)
            throws InvalidAmountException,
            InvalidCategoryException,
            InvalidDescriptionException,
            InvalidDateException,
            InvalidPaymentModeException {

        setAmount(amount);
        setCategory(category);
        setDescription(description);
        setDate(date);
        setPaymentMode(paymentMode);

        expenseId = ++idCounter;
    }

    // Constructor 2: Restore an existing expense from CSV

    public Expense(int expenseId, double amount,
                   String category, String description,
                   String date, String paymentMode)
            throws InvalidAmountException,
            InvalidCategoryException,
            InvalidDescriptionException,
            InvalidDateException,
            InvalidPaymentModeException {

        if (expenseId <= 0) {
            throw new IllegalArgumentException(
                    "Expense ID must be positive"
            );
        }

        setAmount(amount);
        setCategory(category);
        setDescription(description);
        setDate(date);
        setPaymentMode(paymentMode);

        this.expenseId = expenseId;

        restoreIdCounter(expenseId);
    }

    // ID counter management

    public static int getIdCounter() {
        return idCounter;
    }

    public static void restoreIdCounter(int lastId) {

        if (lastId < 0) {
            throw new IllegalArgumentException(
                    "ID counter cannot be negative"
            );
        }

        if (lastId > idCounter) {
            idCounter = lastId;
        }
    }

    // Getters

    public int getExpenseId() {
        return expenseId;
    }

    public double getAmount() {
        return amount;
    }


    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public String getPaymentMode() {
        return paymentMode;
    }


    // Setters with validation

    public void setAmount(double amount)
            throws InvalidAmountException {

        if (amount > 0 && Double.isFinite(amount)) {
            this.amount = amount;
        } else {
            throw new InvalidAmountException(
                    "Amount must be a positive and finite number"
            );
        }
    }


    public void setCategory(String category)
            throws InvalidCategoryException {

        if (category == null || category.isBlank()) {
            throw new InvalidCategoryException(
                    "Category cannot be empty"
            );
        }

        category = category.strip();

        if (!category.matches("[a-zA-Z ]+")) {
            throw new InvalidCategoryException(
                    "Category must contain only letters and spaces"
            );
        }

        this.category = category;
    }


    public void setDescription(String description)
            throws InvalidDescriptionException {

        if (description == null || description.isBlank()) {

            throw new InvalidDescriptionException(
                    "Description cannot be empty"
            );
        }

        description = description.strip();

        if (!description.matches(".*[a-zA-Z].*")) {

            throw new InvalidDescriptionException(
                    "Description must contain at least one letter"
            );
        }

        this.description = description;
    }


    public void setDate(String date)
            throws InvalidDateException {

        if (date == null || date.isBlank()) {
            throw new InvalidDateException(
                    "Date cannot be empty"
            );
        }


        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-uuuu")
                        .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate.parse(date, formatter);
            this.date = date;

        } catch (DateTimeParseException e) {
            throw new InvalidDateException(
                    "Enter a valid date in dd-MM-yyyy format"
            );
        }
    }


    public void setPaymentMode(String paymentMode)
            throws InvalidPaymentModeException {

        if ("Cash".equalsIgnoreCase(paymentMode)) {
            this.paymentMode = "Cash";

        } else if ("UPI".equalsIgnoreCase(paymentMode)) {
            this.paymentMode = "UPI";

        } else {
            throw new InvalidPaymentModeException(
                    "Payment mode must be Cash or UPI"
            );
        }
    }


    // Display expense details

    @Override
    public String toString() {

        return "--------------------------------\n" +
                "Expense ID  : " + expenseId + "\n" +
                "Amount      : " + amount + "\n" +
                "Category    : " + category + "\n" +
                "Description : " + description + "\n" +
                "Date        : " + date + "\n" +
                "Payment Mode: " + paymentMode + "\n" +
                "--------------------------------\n";
    }
}