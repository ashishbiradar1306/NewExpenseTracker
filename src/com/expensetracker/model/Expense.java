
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

    private static int idCounter = 0;

    private final int expenseId;
    private double amount;
    private String category;
    private String description;
    private String date;
    private String paymentMode;

    // Constructor
    public Expense(double amount, String category, String description, String date, String paymentMode)
            throws InvalidAmountException, InvalidCategoryException, InvalidDescriptionException, InvalidDateException,
            InvalidPaymentModeException {

        setAmount(amount);
        setCategory(category);
        setDescription(description);
        setDate(date);
        setPaymentMode(paymentMode);

        // Generate ID after successful validation
        expenseId = ++idCounter;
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

    // Amount validation
    public void setAmount(double amount)
            throws InvalidAmountException {

        if (amount > 0 && Double.isFinite(amount)) {
            this.amount = amount;
        } else {
            throw new InvalidAmountException(
                    "Amount must be a positive and finite number");
        }
    }

    // Category validation
    public void setCategory(String category)
            throws InvalidCategoryException {

        if (category == null || category.isBlank()) {
            throw new InvalidCategoryException(
                    "Category cannot be empty");
        } else {
            this.category = category.strip();
        }
    }

    // Description validation
    public void setDescription(String description)
            throws InvalidDescriptionException {

        if (description == null || description.isBlank()) {
            throw new InvalidDescriptionException(
                    "Description cannot be empty");
        } else {
            this.description = description.strip();

        }
    }

    // Date validation
    public void setDate(String date)
            throws InvalidDateException {

        if (date == null || date.isBlank()) {
            throw new InvalidDateException(
                    "Date cannot be empty");
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-uuuu")
                        .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate.parse(date, formatter);
            this.date = date;
        } catch (DateTimeParseException e) {
            throw new InvalidDateException(
                    "Enter a valid date in dd-MM-yyyy format");
        }
    }

    // Payment mode validation
    public void setPaymentMode(String paymentMode)
            throws InvalidPaymentModeException {

        if ("Cash".equalsIgnoreCase(paymentMode)) {
            this.paymentMode = "Cash";

        } else if ("UPI".equalsIgnoreCase(paymentMode)) {
            this.paymentMode = "UPI";

        } else {
            throw new InvalidPaymentModeException(
                    "Payment mode must be Cash or UPI");
        }
    }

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
