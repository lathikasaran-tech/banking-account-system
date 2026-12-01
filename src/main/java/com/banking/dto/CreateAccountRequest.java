package com.banking.dto;

import com.banking.model.AccountType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Form payload for creating a new bank account.
 */
public class CreateAccountRequest {

    @NotBlank(message = "Account nickname is required.")
    @Size(min = 2, max = 80, message = "Account name must be between 2 and 80 characters.")
    private String accountName;

    @NotNull(message = "Please select an account type.")
    private AccountType accountType = AccountType.SAVINGS;

    @NotBlank(message = "Branch name is required.")
    @Size(min = 2, max = 80, message = "Branch name must be between 2 and 80 characters.")
    private String branchName = "Main Branch";

    @NotNull(message = "Initial deposit amount is required.")
    @DecimalMin(value = "0.00", message = "Initial deposit cannot be negative.")
    @DecimalMax(value = "1000000.00", message = "Initial deposit cannot exceed $1,000,000.00.")
    private BigDecimal initialDeposit = BigDecimal.ZERO;

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public BigDecimal getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(BigDecimal initialDeposit) {
        this.initialDeposit = initialDeposit;
    }
}
