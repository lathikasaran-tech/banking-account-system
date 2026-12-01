package com.banking.service;

import com.banking.dto.AmountOperationRequest;
import com.banking.dto.TransferRequest;
import com.banking.exception.BankingException;
import com.banking.model.BankAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionStatus;
import com.banking.model.TransactionType;
import com.banking.model.User;
import com.banking.repository.BankAccountRepository;
import com.banking.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Executes atomic deposits, withdrawals, transfers, and transaction ledger queries.
 */
@Service
public class TransactionService {

    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final BankAccountService bankAccountService;

    public TransactionService(
            BankAccountRepository bankAccountRepository,
            TransactionRepository transactionRepository,
            BankAccountService bankAccountService) {
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
        this.bankAccountService = bankAccountService;
    }

    @Transactional
    public Transaction deposit(User user, AmountOperationRequest request) {
        BigDecimal amount = normalizeAmount(request.getAmount());
        BankAccount account = lockOwnedAccount(request.getAccountId(), user);

        BigDecimal newBalance = account.getBalance().add(amount).setScale(2, RoundingMode.HALF_UP);
        account.setBalance(newBalance);
        bankAccountRepository.save(account);

        String desc = hasText(request.getDescription())
                ? request.getDescription().trim()
                : "Cash / Online Deposit";

        return recordTransaction(account, TransactionType.DEPOSIT, amount, newBalance, desc, null, null);
    }

    @Transactional
    public Transaction withdraw(User user, AmountOperationRequest request) {
        BigDecimal amount = normalizeAmount(request.getAmount());
        BankAccount account = lockOwnedAccount(request.getAccountId(), user);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new BankingException(
                    String.format("Insufficient balance. Available balance is $%,.2f.", account.getBalance())
            );
        }

        BigDecimal newBalance = account.getBalance().subtract(amount).setScale(2, RoundingMode.HALF_UP);
        account.setBalance(newBalance);
        bankAccountRepository.save(account);

        String desc = hasText(request.getDescription())
                ? request.getDescription().trim()
                : "Cash Withdrawal";

        return recordTransaction(account, TransactionType.WITHDRAWAL, amount, newBalance, desc, null, null);
    }

    @Transactional
    public Transaction transfer(User user, TransferRequest request) {
        BigDecimal amount = normalizeAmount(request.getAmount());
        String targetNumber = request.getTargetAccountNumber().trim();

        BankAccount source = lockOwnedAccount(request.getSourceAccountId(), user);

        if (source.getAccountNumber().equals(targetNumber)) {
            throw new BankingException("Source and destination accounts cannot be the same.");
        }

        BankAccount target = bankAccountRepository.findByAccountNumberForUpdate(targetNumber)
                .orElseThrow(() -> new BankingException("Recipient account number '" + targetNumber + "' was not found."));

        if (!"ACTIVE".equalsIgnoreCase(target.getStatus())) {
            throw new BankingException("Recipient account is not active.");
        }

        if (source.getBalance().compareTo(amount) < 0) {
            throw new BankingException(
                    String.format("Insufficient balance for transfer. Available balance is $%,.2f.", source.getBalance())
            );
        }

        BigDecimal sourceNewBalance = source.getBalance().subtract(amount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal targetNewBalance = target.getBalance().add(amount).setScale(2, RoundingMode.HALF_UP);

        source.setBalance(sourceNewBalance);
        target.setBalance(targetNewBalance);

        bankAccountRepository.save(source);
        bankAccountRepository.save(target);

        String remarks = hasText(request.getDescription())
                ? request.getDescription().trim()
                : "Fund Transfer";

        Transaction debitTx = recordTransaction(
                source,
                TransactionType.TRANSFER_OUT,
                amount,
                sourceNewBalance,
                remarks + " (To " + target.getUser().getFullName() + ")",
                target.getAccountNumber(),
                target.getUser().getFullName()
        );

        recordTransaction(
                target,
                TransactionType.TRANSFER_IN,
                amount,
                targetNewBalance,
                remarks + " (From " + source.getUser().getFullName() + ")",
                source.getAccountNumber(),
                source.getUser().getFullName()
        );

        return debitTx;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getRecentTransactions(User user, int limit) {
        return transactionRepository.findRecentByUser(user, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<Transaction> getFilteredTransactions(User user, Long accountId, TransactionType type) {
        return transactionRepository.findFilteredByUser(user, accountId, type);
    }

    @Transactional(readOnly = true)
    public BigDecimal sumByDirection(List<Transaction> transactions, boolean credit) {
        return transactions.stream()
                .filter(tx -> tx.getTransactionType().isCredit() == credit)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BankAccount lockOwnedAccount(Long accountId, User user) {
        BankAccount account = bankAccountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new BankingException("Selected bank account was not found."));
        if (!account.getUser().getId().equals(user.getId())) {
            throw new BankingException("You are not authorized to access the selected bank account.");
        }
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new BankingException("The selected account is currently inactive.");
        }
        return account;
    }

    private Transaction recordTransaction(
            BankAccount account,
            TransactionType type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String description,
            String counterpartyAcct,
            String counterpartyName) {
        Transaction tx = new Transaction();
        tx.setReferenceNumber(bankAccountService.generateReferenceNumber());
        tx.setTransactionType(type);
        tx.setAmount(amount);
        tx.setBalanceAfter(balanceAfter);
        tx.setDescription(description);
        tx.setCounterpartyAccount(counterpartyAcct);
        tx.setCounterpartyName(counterpartyName);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setBankAccount(account);
        return transactionRepository.save(tx);
    }

    private BigDecimal normalizeAmount(BigDecimal raw) {
        if (raw == null || raw.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Transaction amount must be greater than zero.");
        }
        return raw.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
