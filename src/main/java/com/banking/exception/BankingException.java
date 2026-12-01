package com.banking.exception;

/**
 * Domain exception raised for invalid banking operations such as insufficient funds or missing accounts.
 */
public class BankingException extends RuntimeException {

    public BankingException(String message) {
        super(message);
    }
}
