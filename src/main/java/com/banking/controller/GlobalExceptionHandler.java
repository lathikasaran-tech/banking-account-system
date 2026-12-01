package com.banking.controller;

import com.banking.exception.BankingException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Provides fallback handling for domain exceptions across MVC controllers.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BankingException.class)
    public String handleBankingException(BankingException ex, Model model) {
        model.addAttribute("statusCode", 400);
        model.addAttribute("errorTitle", "Transaction Could Not Be Completed");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }
}
