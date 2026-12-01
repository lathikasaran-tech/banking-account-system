package com.banking.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Form payload for transferring funds between bank accounts.
 */
public class TransferRequest {

    @NotNull(message = "Please select a source account.")
    private Long sourceAccountId;

    @NotBlank(message = "Recipient account number is required.")
    @Size(min = 6, max = 20, message = "Please enter a valid account number.")
    private String targetAccountNumber;

    @NotNull(message = "Please enter a transfer amount.")
    @DecimalMin(value = "0.01", message = "Transfer amount must be at least $0.01.")
    @DecimalMax(value = "1000000.00", message = "Single transfer cannot exceed $1,000,000.00.")
    @Digits(integer = 13, fraction = 2, message = "Amount can have at most 2 decimal places.")
    private BigDecimal amount;

    @Size(max = 200, message = "Remarks cannot exceed 200 characters.")
    private String description;

    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    public void setSourceAccountId(Long sourceAccountId) {
        this.sourceAccountId = sourceAccountId;
    }

    public String getTargetAccountNumber() {
        return targetAccountNumber;
    }

    public void setTargetAccountNumber(String targetAccountNumber) {
        this.targetAccountNumber = targetAccountNumber;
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
