package com.banking.service;

import com.banking.dto.CreateAccountRequest;
import com.banking.exception.BankingException;
import com.banking.model.BankAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionStatus;
import com.banking.model.TransactionType;
import com.banking.model.User;
import com.banking.repository.BankAccountRepository;
import com.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages bank account creation, ownership verification, and balance aggregation.
 */
@Service
public class BankAccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;

    public BankAccountService(
            BankAccountRepository bankAccountRepository,
            TransactionRepository transactionRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<BankAccount> getAccountsForUser(User user) {
        return bankAccountRepository.findByUserOrderByCreatedAtAsc(user);
    }

    @Transactional(readOnly = true)
    public Optional<BankAccount> findByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return Optional.empty();
        }
        return bankAccountRepository.findByAccountNumber(accountNumber.trim());
    }

    @Transactional(readOnly = true)
    public BankAccount getOwnedAccount(Long accountId, User user) {
        return bankAccountRepository.findByIdAndUser(accountId, user)
                .orElseThrow(() -> new BankingException("Selected bank account was not found or does not belong to you."));
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalBalance(User user) {
        return getAccountsForUser(user).stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Opens a new bank account for the customer and logs an opening deposit if > 0.
     */
    @Transactional
    public BankAccount createAccount(User user, CreateAccountRequest request) {
        BigDecimal initialDeposit = request.getInitialDeposit() == null
                ? BigDecimal.ZERO
                : request.getInitialDeposit().setScale(2, RoundingMode.HALF_UP);

        if (initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BankingException("Initial deposit cannot be negative.");
        }

        BankAccount account = new BankAccount();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setAccountName(request.getAccountName().trim());
        account.setAccountType(request.getAccountType());
        account.setBranchName(request.getBranchName().trim());
        account.setBalance(initialDeposit);
        account.setStatus("ACTIVE");
        account.setUser(user);

        BankAccount saved = bankAccountRepository.save(account);

        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
            Transaction openingTx = new Transaction();
            openingTx.setReferenceNumber(generateReferenceNumber());
            openingTx.setTransactionType(TransactionType.DEPOSIT);
            openingTx.setAmount(initialDeposit);
            openingTx.setBalanceAfter(initialDeposit);
            openingTx.setDescription("Opening Account Deposit");
            openingTx.setStatus(TransactionStatus.COMPLETED);
            openingTx.setBankAccount(saved);
            transactionRepository.save(openingTx);
        }

        return saved;
    }

    public String generateUniqueAccountNumber() {
        String candidate;
        do {
            long number = 1000000000L + Math.abs(RANDOM.nextLong() % 9000000000L);
            candidate = String.valueOf(number);
        } while (bankAccountRepository.existsByAccountNumber(candidate));
        return candidate;
    }

    public String generateReferenceNumber() {
        String candidate;
        do {
            candidate = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        } while (transactionRepository.existsByReferenceNumber(candidate));
        return candidate;
    }
}
