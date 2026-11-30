package com.expensetracker.exception;
import com.expensetracker.exception.InvalidCategoryException;

public class InvalidCategoryException extends Exception {
    public InvalidCategoryException(String message){
        super(message);
    }
}
