package com.banking.model;

/**
 * Supported bank account types.
 */
public enum AccountType {
    SAVINGS("Savings Account", "3.50% APY"),
    CHECKING("Checking Account", "0.50% APY"),
    BUSINESS("Business Account", "2.00% APY");

    private final String displayName;
    private final String interestRate;

    AccountType(String displayName, String interestRate) {
        this.displayName = displayName;
        this.interestRate = interestRate;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getInterestRate() {
        return interestRate;
    }
}
