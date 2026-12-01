package com.banking.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Form payload for deposit and withdrawal operations.
 */
public class AmountOperationRequest {

    @NotNull(message = "Please select a bank account.")
    private Long accountId;

    @NotNull(message = "Please enter an amount.")
    @DecimalMin(value = "0.01", message = "Amount must be at least $0.01.")
    @DecimalMax(value = "1000000.00", message = "Single transaction cannot exceed $1,000,000.00.")
    @Digits(integer = 13, fraction = 2, message = "Amount can have at most 2 decimal places.")
    private BigDecimal amount;

    @Size(max = 200, message = "Description cannot exceed 200 characters.")
    private String description;

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
